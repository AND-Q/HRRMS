package com.hrrms.resume.parse;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hrrms.resume.dto.ParseTaskSubmitResponse;
import com.hrrms.resume.entity.Resume;
import com.hrrms.resume.entity.ResumeParseTask;
import com.hrrms.resume.mapper.ResumeMapper;
import com.hrrms.resume.mapper.ResumeParseTaskMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResumeParseTaskServiceTest {

    private ResumeMapper resumeMapper;
    private ResumeParseTaskMapper taskMapper;
    private ResumeParseWorker worker;
    private ResumeParseTaskService service;

    @BeforeEach
    void setUp() {
        resumeMapper = mock(ResumeMapper.class);
        taskMapper = mock(ResumeParseTaskMapper.class);
        worker = mock(ResumeParseWorker.class);
        service = new ResumeParseTaskService(resumeMapper, taskMapper, worker);
    }

    @Test
    void duplicatePendingTaskIsReusedWithoutInsertOrAsyncSubmit() {
        Resume resume = resume(1L, "sha-1");
        when(resumeMapper.selectById(1L)).thenReturn(resume);
        ResumeParseTask existing = task(101L, 1L, ParseTaskStatus.PENDING, false);
        when(taskMapper.selectOne(any(Wrapper.class))).thenReturn(existing);

        ParseTaskSubmitResponse response = service.submitParse(1L, false);

        assertThat(response.isReused()).isTrue();
        assertThat(response.getTaskId()).isEqualTo(101L);
        assertThat(response.getStatus()).isEqualTo(ParseTaskStatus.PENDING);
        verify(taskMapper, never()).insert(any(ResumeParseTask.class));
        verify(worker, never()).submit(anyLong());
    }

    @Test
    void sha256CacheHitCopiesStructuredFieldsAndDoesNotSubmitAsync() {
        Resume current = resume(1L, "same-sha");
        when(resumeMapper.selectById(1L)).thenReturn(current);
        when(taskMapper.selectOne(any(Wrapper.class))).thenReturn(null);

        Resume cached = resume(2L, "same-sha");
        cached.setParseStatus(2);
        cached.setStructuredJson("{\"applicantName\":\"张三\"}");
        cached.setHighestDegree("BACHELOR");
        cached.setYearsOfExperience(1.0);
        cached.setNormalizedSkills("[\"Java\"]");
        cached.setCandidateName("张三");
        cached.setPhone("13800000001");
        cached.setEducationBackground("示例大学");
        cached.setWorkExperience("示例公司");
        cached.setSkills("Java");
        when(resumeMapper.selectOne(any(Wrapper.class))).thenReturn(cached);
        doAnswer(invocation -> {
            ResumeParseTask task = invocation.getArgument(0);
            task.setId(202L);
            return 1;
        }).when(taskMapper).insert(any(ResumeParseTask.class));

        ParseTaskSubmitResponse response = service.submitParse(1L, false);

        assertThat(response.isCacheHit()).isTrue();
        assertThat(response.getStatus()).isEqualTo(ParseTaskStatus.SUCCEEDED);
        assertThat(response.getTaskId()).isEqualTo(202L);
        verify(worker, never()).submit(anyLong());

        ArgumentCaptor<Resume> updateCaptor = ArgumentCaptor.forClass(Resume.class);
        verify(resumeMapper).updateById(updateCaptor.capture());
        Resume update = updateCaptor.getValue();
        assertThat(update.getId()).isEqualTo(1L);
        assertThat(update.getParseStatus()).isEqualTo(2);
        assertThat(update.getIsParsed()).isTrue();
        assertThat(update.getCandidateName()).isEqualTo("张三");
        assertThat(update.getStructuredJson()).isEqualTo("{\"applicantName\":\"张三\"}");
        assertThat(update.getNormalizedSkills()).isEqualTo("[\"Java\"]");
    }

    @Test
    void alreadyParsedResumeIsSelfCacheHitWithoutAsyncOrUpdate() {
        Resume current = resume(1L, "sha-self");
        current.setParseStatus(2);
        current.setStructuredJson("{\"applicantName\":\"张三\"}");
        when(resumeMapper.selectById(1L)).thenReturn(current);
        when(taskMapper.selectOne(any(Wrapper.class))).thenReturn(null);
        doAnswer(invocation -> {
            ResumeParseTask task = invocation.getArgument(0);
            task.setId(404L);
            return 1;
        }).when(taskMapper).insert(any(ResumeParseTask.class));

        ParseTaskSubmitResponse response = service.submitParse(1L, false);

        assertThat(response.isCacheHit()).isTrue();
        assertThat(response.getStatus()).isEqualTo(ParseTaskStatus.SUCCEEDED);
        assertThat(response.getTaskId()).isEqualTo(404L);
        verify(worker, never()).submit(anyLong());
        verify(resumeMapper, never()).selectOne(any(Wrapper.class));
        verify(resumeMapper, never()).updateById(any(Resume.class));
    }

    @Test
    void newTaskIsSubmittedToAsyncExecutor() {
        Resume current = resume(1L, "new-sha");
        when(resumeMapper.selectById(1L)).thenReturn(current);
        when(taskMapper.selectOne(any(Wrapper.class))).thenReturn(null);
        when(resumeMapper.selectOne(any(Wrapper.class))).thenReturn(null);
        doAnswer(invocation -> {
            ResumeParseTask task = invocation.getArgument(0);
            task.setId(303L);
            return 1;
        }).when(taskMapper).insert(any(ResumeParseTask.class));

        ParseTaskSubmitResponse response = service.submitParse(1L, false);

        assertThat(response.getTaskId()).isEqualTo(303L);
        assertThat(response.getStatus()).isEqualTo(ParseTaskStatus.PENDING);
        assertThat(response.isReused()).isFalse();
        assertThat(response.isCacheHit()).isFalse();
        verify(worker).submit(303L);
        verify(resumeMapper).updateById(any(Resume.class));
    }

    private Resume resume(Long id, String sha) {
        Resume resume = new Resume();
        resume.setId(id);
        resume.setFilePath("/tmp/" + id + ".pdf");
        resume.setFileSha256(sha);
        resume.setParseStatus(0);
        return resume;
    }

    private ResumeParseTask task(Long id, Long resumeId, String status, boolean cacheHit) {
        ResumeParseTask task = new ResumeParseTask();
        task.setId(id);
        task.setResumeId(resumeId);
        task.setStatus(status);
        task.setAttemptCount(0);
        task.setMaxAttempts(3);
        task.setCacheHit(cacheHit);
        task.setTraceId("trace-" + id);
        return task;
    }
}