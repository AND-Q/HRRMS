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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ResumeParseWorkerTest {

    private ResumeParseTaskMapper taskMapper;
    private ResumeMapper resumeMapper;
    private FileParserService fileParserService;
    private ResumeFileStorageService resumeFileStorageService;
    private DeepSeekParserService deepSeekParserService;
    private SkillNormalizer skillNormalizer;
    private ResumeParseWorker worker;

    @TempDir
    File tempDir;

    @BeforeEach
    void setUp() throws IOException {
        taskMapper = mock(ResumeParseTaskMapper.class);
        resumeMapper = mock(ResumeMapper.class);
        fileParserService = mock(FileParserService.class);
        resumeFileStorageService = mock(ResumeFileStorageService.class);
        deepSeekParserService = mock(DeepSeekParserService.class);
        skillNormalizer = mock(SkillNormalizer.class);
        File storedFile = new File(tempDir, "resume.pdf");
        Files.writeString(storedFile.toPath(), "dummy");
        when(resumeFileStorageService.openAsFile(any(), any()))
                .thenReturn(new StoredFileResource(storedFile, false));
        worker = new ResumeParseWorker(
                taskMapper, resumeMapper, fileParserService, resumeFileStorageService,
                deepSeekParserService, skillNormalizer, new ResumeSummaryFormatter(), new ObjectMapper(),
                new ParseProperties(), transactionTemplate(), mock(TaskExecutor.class));
    }

    @Test
    void successfulTaskWritesStructuredAndLegacyFields() throws Exception {
        ResumeParseTask task = task(1L, 10L, 1, 3);
        Resume resume = resume(10L);
        when(taskMapper.claim(eq(1L), any(LocalDateTime.class))).thenReturn(1);
        when(taskMapper.selectById(1L)).thenReturn(task);
        when(resumeMapper.selectById(10L)).thenReturn(resume);
        when(fileParserService.extractTextForParse(any(File.class)))
                .thenReturn("这是一段足够长的简历文本，包含教育和技能信息。");
        when(deepSeekParserService.parseResumeText(anyString(), any(ParseContext.class)))
                .thenReturn(resumeData());
        when(skillNormalizer.normalize(anyList())).thenReturn(List.of("Java", "Spring Boot"));
        when(taskMapper.finishIfOwned(eq(1L), eq(1), eq(ParseTaskStatus.SUCCEEDED),
                isNull(), isNull(), isNull())).thenReturn(1);

        worker.runTask(1L);

        verify(taskMapper).finishIfOwned(eq(1L), eq(1), eq(ParseTaskStatus.SUCCEEDED),
                isNull(), isNull(), isNull());
        ArgumentCaptor<Resume> captor = ArgumentCaptor.forClass(Resume.class);
        verify(resumeMapper).updateById(captor.capture());
        Resume update = captor.getValue();
        assertThat(update.getParseStatus()).isEqualTo(2);
        assertThat(update.getIsParsed()).isTrue();
        assertThat(update.getCandidateName()).isEqualTo("张三");
        assertThat(update.getHighestDegree()).isEqualTo("BACHELOR");
        assertThat(update.getYearsOfExperience()).isEqualTo(1.0);
        assertThat(update.getSkills()).isEqualTo("Java、Spring Boot");
        assertThat(update.getStructuredJson()).contains("\"applicantName\":\"张三\"");
        assertThat(update.getNormalizedSkills()).contains("Java");
    }

    @Test
    void claimFailureSkipsFileAndLlm() {
        when(taskMapper.claim(eq(1L), any(LocalDateTime.class))).thenReturn(0);

        worker.runTask(1L);

        verifyNoInteractions(fileParserService, deepSeekParserService);
    }

    @Test
    void scannedPdfIsDeadWithoutCallingLlm() {
        ResumeParseTask task = task(1L, 10L, 1, 3);
        when(taskMapper.claim(eq(1L), any(LocalDateTime.class))).thenReturn(1);
        when(taskMapper.selectById(1L)).thenReturn(task);
        when(resumeMapper.selectById(10L)).thenReturn(resume(10L));
        when(fileParserService.extractTextForParse(any(File.class)))
                .thenThrow(new ResumeParseException(
                        ParseErrorCode.SCANNED_PDF_UNSUPPORTED, "疑似扫描件", false));
        when(taskMapper.finishIfOwned(eq(1L), eq(1), eq(ParseTaskStatus.DEAD),
                isNull(), eq(ParseErrorCode.SCANNED_PDF_UNSUPPORTED), anyString())).thenReturn(1);

        worker.runTask(1L);

        verify(taskMapper).finishIfOwned(eq(1L), eq(1), eq(ParseTaskStatus.DEAD),
                isNull(), eq(ParseErrorCode.SCANNED_PDF_UNSUPPORTED), anyString());
        verify(deepSeekParserService, never()).parseResumeText(anyString(), any(ParseContext.class));
        verify(resumeMapper).updateById(any(Resume.class));
    }

    @Test
    void successfulResultDiscardedWhenTaskOwnershipLost() throws Exception {
        ResumeParseTask task = task(1L, 10L, 1, 3);
        when(taskMapper.claim(eq(1L), any(LocalDateTime.class))).thenReturn(1);
        when(taskMapper.selectById(1L)).thenReturn(task);
        when(resumeMapper.selectById(10L)).thenReturn(resume(10L));
        when(fileParserService.extractTextForParse(any(File.class))).thenReturn("足够长的简历文本内容，用于测试。");
        when(deepSeekParserService.parseResumeText(anyString(), any(ParseContext.class)))
                .thenReturn(resumeData());
        when(skillNormalizer.normalize(anyList())).thenReturn(List.of("Java"));
        when(taskMapper.finishIfOwned(eq(1L), eq(1), eq(ParseTaskStatus.SUCCEEDED),
                isNull(), isNull(), isNull())).thenReturn(0);

        worker.runTask(1L);

        verify(resumeMapper, never()).updateById(any(Resume.class));
    }

    @Test
    void failedResultDoesNotOverwriteResumeWhenTaskOwnershipLost() {
        ResumeParseTask task = task(1L, 10L, 1, 3);
        when(taskMapper.claim(eq(1L), any(LocalDateTime.class))).thenReturn(1);
        when(taskMapper.selectById(1L)).thenReturn(task);
        when(resumeMapper.selectById(10L)).thenReturn(resume(10L));
        when(fileParserService.extractTextForParse(any(File.class)))
                .thenThrow(new ResumeParseException(
                        ParseErrorCode.SCANNED_PDF_UNSUPPORTED, "疑似扫描件", false));
        when(taskMapper.finishIfOwned(eq(1L), eq(1), eq(ParseTaskStatus.DEAD),
                isNull(), eq(ParseErrorCode.SCANNED_PDF_UNSUPPORTED), anyString())).thenReturn(0);

        worker.runTask(1L);

        verify(resumeMapper, never()).updateById(any(Resume.class));
    }

    @Test
    void expiredLeaseIsRequeuedWithBackoff() {
        ResumeParseTask task = task(1L, 10L, 1, 3);
        when(taskMapper.findExpiredLeases(50)).thenReturn(List.of(task));
        when(taskMapper.recoverExpiredTask(eq(1L), eq(ParseTaskStatus.PENDING),
                any(LocalDateTime.class), eq("LEASE_EXPIRED"), anyString())).thenReturn(1);

        int recovered = worker.recoverExpiredTasks();

        assertThat(recovered).isEqualTo(1);
        ArgumentCaptor<LocalDateTime> nextRetry = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(taskMapper).recoverExpiredTask(eq(1L), eq(ParseTaskStatus.PENDING),
                nextRetry.capture(), eq("LEASE_EXPIRED"), anyString());
        assertThat(nextRetry.getValue()).isAfter(LocalDateTime.now().minusSeconds(5));
        verify(resumeMapper, never()).updateById(any(Resume.class));
    }

    @Test
    void expiredLeaseAtMaxAttemptsBecomesDead() {
        ResumeParseTask task = task(1L, 10L, 3, 3);
        when(taskMapper.findExpiredLeases(50)).thenReturn(List.of(task));
        when(taskMapper.recoverExpiredTask(eq(1L), eq(ParseTaskStatus.DEAD),
                isNull(), eq("LEASE_EXPIRED"), anyString())).thenReturn(1);

        worker.recoverExpiredTasks();

        verify(taskMapper).recoverExpiredTask(eq(1L), eq(ParseTaskStatus.DEAD),
                isNull(), eq("LEASE_EXPIRED"), anyString());
        ArgumentCaptor<Resume> captor = ArgumentCaptor.forClass(Resume.class);
        verify(resumeMapper).updateById(captor.capture());
        assertThat(captor.getValue().getParseStatus()).isEqualTo(3);
    }

    @Test
    void expiredLeaseCasMissDoesNotOverwriteResumeStatus() {
        ResumeParseTask task = task(1L, 10L, 3, 3);
        when(taskMapper.findExpiredLeases(50)).thenReturn(List.of(task));
        when(taskMapper.recoverExpiredTask(eq(1L), eq(ParseTaskStatus.DEAD),
                isNull(), eq("LEASE_EXPIRED"), anyString())).thenReturn(0);

        int recovered = worker.recoverExpiredTasks();

        assertThat(recovered).isZero();
        verify(resumeMapper, never()).updateById(any(Resume.class));
    }

    private TransactionTemplate transactionTemplate() {
        TransactionTemplate template = mock(TransactionTemplate.class);
        doAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(new SimpleTransactionStatus());
        }).when(template).execute(any(TransactionCallback.class));
        return template;
    }

    private ResumeParseTask task(Long id, Long resumeId, int attempt, int max) {
        ResumeParseTask task = new ResumeParseTask();
        task.setId(id);
        task.setResumeId(resumeId);
        task.setStatus(ParseTaskStatus.PARSING);
        task.setAttemptCount(attempt);
        task.setMaxAttempts(max);
        task.setTraceId("trace-" + id);
        return task;
    }

    private Resume resume(Long id) {
        Resume resume = new Resume();
        resume.setId(id);
        resume.setFilePath("/tmp/" + id + ".pdf");
        return resume;
    }

    private ResumeData resumeData() {
        ResumeData data = new ResumeData();
        data.setApplicantName("张三");
        data.setHighestDegree("BACHELOR");
        data.setYearsOfExperience(1.0);
        data.setSkills(List.of("Java", "Spring Boot"));
        ResumeData.EducationItem education = new ResumeData.EducationItem();
        education.setSchool("示例大学");
        education.setMajor("计算机");
        education.setDegree("本科");
        data.setEducations(List.of(education));
        return data;
    }
}