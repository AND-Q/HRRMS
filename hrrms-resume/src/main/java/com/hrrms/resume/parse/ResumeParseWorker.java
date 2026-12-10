package com.hrrms.resume.parse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrrms.resume.dto.ResumeData;
import com.hrrms.resume.entity.Resume;
import com.hrrms.resume.entity.ResumeParseTask;
import com.hrrms.resume.mapper.ResumeMapper;
import com.hrrms.resume.mapper.ResumeParseTaskMapper;
import com.hrrms.resume.service.DeepSeekParserService;
import com.hrrms.resume.service.FileParserService;
import com.hrrms.resume.storage.ResumeFileStorageService;
import com.hrrms.resume.storage.StoredFileResource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 简历异步解析 Worker：DB 原子抢占 + 租约 + 重试 + 结构化回写。
 */
@Slf4j
@Component
public class ResumeParseWorker {

    private final ResumeParseTaskMapper taskMapper;
    private final ResumeMapper resumeMapper;
    private final FileParserService fileParserService;
    private final ResumeFileStorageService resumeFileStorageService;
    private final DeepSeekParserService deepSeekParserService;
    private final SkillNormalizer skillNormalizer;
    private final ResumeSummaryFormatter summaryFormatter;
    private final ObjectMapper objectMapper;
    private final ParseProperties parseProperties;
    private final TransactionTemplate transactionTemplate;
    private final TaskExecutor executor;

    public ResumeParseWorker(ResumeParseTaskMapper taskMapper,
                             ResumeMapper resumeMapper,
                             FileParserService fileParserService,
                             ResumeFileStorageService resumeFileStorageService,
                             DeepSeekParserService deepSeekParserService,
                             SkillNormalizer skillNormalizer,
                             ResumeSummaryFormatter summaryFormatter,
                             ObjectMapper objectMapper,
                             ParseProperties parseProperties,
                             TransactionTemplate transactionTemplate,
                             @Qualifier("resumeParseExecutor") TaskExecutor executor) {
        this.taskMapper = taskMapper;
        this.resumeMapper = resumeMapper;
        this.fileParserService = fileParserService;
        this.resumeFileStorageService = resumeFileStorageService;
        this.deepSeekParserService = deepSeekParserService;
        this.skillNormalizer = skillNormalizer;
        this.summaryFormatter = summaryFormatter;
        this.objectMapper = objectMapper;
        this.parseProperties = parseProperties;
        this.transactionTemplate = transactionTemplate;
        this.executor = executor;
    }

    /**
     * 提交到专用线程池；线程池满时任务仍保留在 DB，由巡检兜底。
     */
    public void submit(Long taskId) {
        try {
            executor.execute(() -> runTask(taskId));
        } catch (RuntimeException e) {
            log.warn("提交解析任务失败，保留在 DB 等待巡检: taskId={}", taskId, e);
        }
    }

    /**
     * 执行单个任务。claim 失败（已被其他线程执行）时直接退出。
     */
    public void runTask(Long taskId) {
        int claimed;
        try {
            claimed = taskMapper.claim(taskId, LocalDateTime.now().plusSeconds(parseProperties.getLeaseSeconds()));
        } catch (Exception e) {
            log.error("抢占解析任务失败: taskId={}", taskId, e);
            return;
        }
        if (claimed != 1) {
            log.debug("任务未被抢占，跳过: taskId={}", taskId);
            return;
        }

        ResumeParseTask task = taskMapper.selectById(taskId);
        if (task == null) {
            return;
        }
        Resume resume = resumeMapper.selectById(task.getResumeId());
        if (resume == null) {
            fail(task, ParseErrorCode.RESUME_NOT_FOUND, "简历不存在", false);
            return;
        }
        if (resume.getFilePath() == null || resume.getFilePath().isBlank()) {
            fail(task, ParseErrorCode.FILE_NOT_FOUND, "简历文件路径为空", false);
            return;
        }

        try {
            String text;
            try (StoredFileResource resource = resumeFileStorageService.openAsFile(
                    resume.getFilePath(), resume.getOriginalFilename())) {
                text = fileParserService.extractTextForParse(resource.getFile());
            } catch (ResumeParseException e) {
                throw e;
            } catch (Exception e) {
                throw new ResumeParseException(ParseErrorCode.FILE_READ_ERROR,
                        "读取简历存储失败: " + safeMessage(e), true, e);
            }
            ResumeData data = deepSeekParserService.parseResumeText(text,
                    new ParseContext(task.getTraceId(), task.getId(), task.getResumeId()));
            List<String> normalizedSkills = skillNormalizer.normalize(data.getSkills());

            Resume update = new Resume();
            update.setId(resume.getId());
            update.setCandidateName(data.getApplicantName());
            update.setPhone(data.getPhoneNumber());
            update.setEducationBackground(summaryFormatter.formatEducations(data.getEducations()));
            update.setWorkExperience(summaryFormatter.formatExperiences(
                    data.getExperiences(), data.getProjects()));
            update.setSkills(summaryFormatter.formatSkills(normalizedSkills));
            update.setStructuredJson(objectMapper.writeValueAsString(data));
            update.setHighestDegree(data.getHighestDegree());
            update.setYearsOfExperience(data.getYearsOfExperience() == null
                    ? 0.0 : data.getYearsOfExperience());
            update.setNormalizedSkills(objectMapper.writeValueAsString(normalizedSkills));
            update.setIsParsed(true);
            update.setParseStatus(2);

            Boolean applied = transactionTemplate.execute(tx -> {
                int updated = taskMapper.finishIfOwned(task.getId(), task.getAttemptCount(),
                        ParseTaskStatus.SUCCEEDED, null, null, null);
                if (updated != 1) {
                    return false;
                }
                resumeMapper.updateById(update);
                return true;
            });
            if (!Boolean.TRUE.equals(applied)) {
                log.warn("任务所有权已失守，放弃成功结果: taskId={}, attempt={}",
                        task.getId(), task.getAttemptCount());
                return;
            }
            log.info("简历解析成功: resumeId={}, taskId={}, traceId={}",
                    task.getResumeId(), task.getId(), task.getTraceId());
        } catch (ResumeParseException e) {
            fail(task, e.getErrorCode(), e.getMessage(), e.isRetryable());
        } catch (Exception e) {
            log.error("简历解析异常: taskId={}, traceId={}", task.getId(), task.getTraceId(), e);
            fail(task, ParseErrorCode.INTERNAL_ERROR, safeMessage(e), true);
        }
    }

    /**
     * 定时巡检：回收租约超时任务；未到上限则退避重试，达到上限则 DEAD。
     *
     * @return 回收任务数
     */
    public int recoverExpiredTasks() {
        List<ResumeParseTask> expired = taskMapper.findExpiredLeases(50);
        if (expired == null || expired.isEmpty()) {
            return 0;
        }
        int recovered = 0;
        for (ResumeParseTask task : expired) {
            int attempt = task.getAttemptCount() == null ? 0 : task.getAttemptCount();
            int max = task.getMaxAttempts() == null ? 3 : task.getMaxAttempts();
            int updated;
            if (attempt >= max) {
                updated = taskMapper.recoverExpiredTask(task.getId(), ParseTaskStatus.DEAD,
                        null, "LEASE_EXPIRED", "任务执行租约超时且已达最大尝试次数");
                // CAS 成功才回写 resume，避免慢 Worker 刚写 SUCCEEDED 后被覆盖
                if (updated == 1) {
                    updateResumeFailed(task.getResumeId());
                }
            } else {
                updated = taskMapper.recoverExpiredTask(task.getId(), ParseTaskStatus.PENDING,
                        LocalDateTime.now().plusSeconds(backoffSeconds(attempt)),
                        "LEASE_EXPIRED", "任务执行租约超时，已回收重试");
            }
            if (updated == 1) {
                recovered++;
            } else {
                log.info("租约回收 CAS 未命中，任务可能已被 Worker 完成: taskId={}", task.getId());
            }
        }
        return recovered;
    }

    /**
     * 定时巡检：捞取到期的 PENDING 任务投入线程池。
     */
    public int submitDuePendingTasks() {
        List<ResumeParseTask> due = taskMapper.findDuePending(50);
        if (due == null || due.isEmpty()) {
            return 0;
        }
        for (ResumeParseTask task : due) {
            submit(task.getId());
        }
        return due.size();
    }

    private void fail(ResumeParseTask task, String errorCode,
                      String message, boolean retryable) {
        int attempt = task.getAttemptCount() == null ? 0 : task.getAttemptCount();
        int max = task.getMaxAttempts() == null ? 3 : task.getMaxAttempts();
        String safeMessage = truncateMessage(message);

        boolean dead = !retryable || attempt >= max;
        String targetStatus = dead ? ParseTaskStatus.DEAD : ParseTaskStatus.PENDING;
        LocalDateTime nextRetry = dead ? null
                : LocalDateTime.now().plusSeconds(backoffSeconds(attempt));

        Boolean applied = transactionTemplate.execute(tx -> {
            int updated = taskMapper.finishIfOwned(task.getId(), task.getAttemptCount(),
                    targetStatus, nextRetry, errorCode, safeMessage);
            if (updated != 1) {
                return false;
            }
            if (dead) {
                updateResumeFailed(task.getResumeId());
            }
            return true;
        });
        if (!Boolean.TRUE.equals(applied)) {
            log.warn("任务所有权已失守，放弃失败/重试写回: taskId={}, attempt={}",
                    task.getId(), task.getAttemptCount());
            return;
        }
        if (dead) {
            log.warn("简历解析最终失败: taskId={}, errorCode={}, attempt={}/{}",
                    task.getId(), errorCode, attempt, max);
        } else {
            log.warn("简历解析失败，{} 秒后重试: taskId={}, errorCode={}, attempt={}/{}",
                    backoffSeconds(attempt), task.getId(), errorCode, attempt, max);
        }
    }

    private void updateResumeFailed(Long resumeId) {
        if (resumeId == null) {
            return;
        }
        Resume update = new Resume();
        update.setId(resumeId);
        update.setParseStatus(3);
        update.setIsParsed(false);
        resumeMapper.updateById(update);
    }

    private long backoffSeconds(int attempt) {
        if (attempt <= 1) {
            return 30;
        }
        if (attempt == 2) {
            return 120;
        }
        return 300;
    }

    private String safeMessage(Throwable error) {
        String message = error.getMessage();
        return message == null ? error.getClass().getSimpleName() : message;
    }

    private String truncateMessage(String message) {
        if (message == null) {
            return null;
        }
        return message.length() <= 1000 ? message : message.substring(0, 1000);
    }

    /**
     * 供测试/运维构造 traceId。
     */
    public static String newTraceId() {
        return UUID.randomUUID().toString();
    }
}