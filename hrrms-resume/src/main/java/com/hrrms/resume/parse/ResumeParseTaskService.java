package com.hrrms.resume.parse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.resume.dto.ParseTaskStatusVO;
import com.hrrms.resume.dto.ParseTaskSubmitResponse;
import com.hrrms.resume.entity.Resume;
import com.hrrms.resume.entity.ResumeParseTask;
import com.hrrms.resume.mapper.ResumeMapper;
import com.hrrms.resume.mapper.ResumeParseTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 异步解析任务编排：幂等提交、SHA-256 缓存复用、状态查询。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeParseTaskService {

    private final ResumeMapper resumeMapper;
    private final ResumeParseTaskMapper taskMapper;
    private final ResumeParseWorker worker;

    /**
     * 提交解析任务。同一简历已有 PENDING/PARSING 任务时幂等返回。
     */
    @Transactional
    public ParseTaskSubmitResponse submitParse(Long resumeId, boolean force) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
        }
        if (!StringUtils.hasText(resume.getFilePath())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "简历文件不存在");
        }

        ResumeParseTask existing = findActiveTask(resumeId);
        if (existing != null) {
            log.info("复用已有解析任务: resumeId={}, taskId={}, status={}",
                    resumeId, existing.getId(), existing.getStatus());
            return toSubmitResponse(existing, true, Boolean.TRUE.equals(existing.getCacheHit()));
        }

        // 当前简历自己已经解析成功：直接记录一条缓存任务，不再调用 LLM
        if (!force && Integer.valueOf(2).equals(resume.getParseStatus())
                && StringUtils.hasText(resume.getStructuredJson())) {
            ResumeParseTask task = newTask(resumeId, resume.getFileSha256(),
                    ParseTaskStatus.SUCCEEDED, true);
            taskMapper.insert(task);
            log.info("当前简历已解析，自身缓存复用: resumeId={}, taskId={}", resumeId, task.getId());
            return toSubmitResponse(task, false, true);
        }

        if (!force && StringUtils.hasText(resume.getFileSha256())) {
            Resume cached = findCachedResume(resume.getFileSha256(), resumeId);
            if (cached != null) {
                copyStructuredFields(cached, resumeId);
                ResumeParseTask task = newTask(resumeId, resume.getFileSha256(),
                        ParseTaskStatus.SUCCEEDED, true);
                taskMapper.insert(task);
                log.info("命中 SHA-256 解析缓存: resumeId={}, sourceResumeId={}, taskId={}",
                        resumeId, cached.getId(), task.getId());
                return toSubmitResponse(task, false, true);
            }
        }

        ResumeParseTask task = newTask(resumeId, resume.getFileSha256(),
                ParseTaskStatus.PENDING, false);
        taskMapper.insert(task);

        Resume update = new Resume();
        update.setId(resumeId);
        update.setParseStatus(1);
        update.setIsParsed(false);
        resumeMapper.updateById(update);

        scheduleAfterCommit(task.getId());
        log.info("提交异步解析任务: resumeId={}, taskId={}, traceId={}, force={}",
                resumeId, task.getId(), task.getTraceId(), force);
        return toSubmitResponse(task, false, false);
    }

    public ParseTaskStatusVO getLatestStatus(Long resumeId) {
        ResumeParseTask task = taskMapper.selectOne(new LambdaQueryWrapper<ResumeParseTask>()
                .eq(ResumeParseTask::getResumeId, resumeId)
                .orderByDesc(ResumeParseTask::getId)
                .last("LIMIT 1"));
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "该简历还没有解析任务");
        }
        return toStatusVO(task);
    }

    public ParseTaskStatusVO getTaskStatus(Long taskId) {
        ResumeParseTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return toStatusVO(task);
    }

    private ResumeParseTask findActiveTask(Long resumeId) {
        return taskMapper.selectOne(new LambdaQueryWrapper<ResumeParseTask>()
                .eq(ResumeParseTask::getResumeId, resumeId)
                .in(ResumeParseTask::getStatus, ParseTaskStatus.PENDING, ParseTaskStatus.PARSING)
                .orderByDesc(ResumeParseTask::getId)
                .last("LIMIT 1"));
    }

    private Resume findCachedResume(String fileSha256, Long currentResumeId) {
        return resumeMapper.selectOne(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getFileSha256, fileSha256)
                .eq(Resume::getParseStatus, 2)
                .isNotNull(Resume::getStructuredJson)
                .ne(Resume::getId, currentResumeId)
                .orderByDesc(Resume::getId)
                .last("LIMIT 1"));
    }

    private void copyStructuredFields(Resume source, Long targetResumeId) {
        Resume update = new Resume();
        update.setId(targetResumeId);
        update.setCandidateName(source.getCandidateName());
        update.setPhone(source.getPhone());
        update.setEducationBackground(source.getEducationBackground());
        update.setWorkExperience(source.getWorkExperience());
        update.setSkills(source.getSkills());
        update.setStructuredJson(source.getStructuredJson());
        update.setHighestDegree(source.getHighestDegree());
        update.setYearsOfExperience(source.getYearsOfExperience());
        update.setNormalizedSkills(source.getNormalizedSkills());
        update.setIsParsed(true);
        update.setParseStatus(2);
        resumeMapper.updateById(update);
    }

    private ResumeParseTask newTask(Long resumeId, String fileSha256,
                                    String status, boolean cacheHit) {
        ResumeParseTask task = new ResumeParseTask();
        task.setResumeId(resumeId);
        task.setFileSha256(fileSha256);
        task.setStatus(status);
        task.setAttemptCount(0);
        task.setMaxAttempts(3);
        task.setCacheHit(cacheHit);
        task.setTraceId(UUID.randomUUID().toString());
        task.setCreateTime(LocalDateTime.now());
        return task;
    }

    private void scheduleAfterCommit(Long taskId) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    worker.submit(taskId);
                }
            });
        } else {
            worker.submit(taskId);
        }
    }

    private ParseTaskSubmitResponse toSubmitResponse(ResumeParseTask task,
                                                     boolean reused, boolean cacheHit) {
        ParseTaskSubmitResponse response = new ParseTaskSubmitResponse();
        response.setTaskId(task.getId());
        response.setResumeId(task.getResumeId());
        response.setStatus(task.getStatus());
        response.setReused(reused);
        response.setCacheHit(cacheHit);
        response.setTraceId(task.getTraceId());
        return response;
    }

    private ParseTaskStatusVO toStatusVO(ResumeParseTask task) {
        ParseTaskStatusVO vo = new ParseTaskStatusVO();
        vo.setTaskId(task.getId());
        vo.setResumeId(task.getResumeId());
        vo.setStatus(task.getStatus());
        vo.setAttemptCount(task.getAttemptCount());
        vo.setMaxAttempts(task.getMaxAttempts());
        vo.setCacheHit(task.getCacheHit());
        vo.setErrorCode(task.getErrorCode());
        vo.setErrorMessage(task.getErrorMessage());
        vo.setTraceId(task.getTraceId());
        vo.setUpdateTime(task.getUpdateTime());
        return vo;
    }
}