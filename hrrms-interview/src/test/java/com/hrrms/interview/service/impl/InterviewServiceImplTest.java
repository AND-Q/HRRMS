package com.hrrms.interview.service.impl;

import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.interview.dto.InterviewCreateRequest;
import com.hrrms.interview.dto.InterviewUpdateRequest;
import com.hrrms.interview.entity.Interview;
import com.hrrms.interview.feign.JobServiceClient;
import com.hrrms.interview.feign.ResumeServiceClient;
import com.hrrms.interview.feign.UserServiceClient;
import com.hrrms.interview.mapper.InterviewMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceImplTest {

    @Mock
    private ResumeServiceClient resumeServiceClient;
    @Mock
    private JobServiceClient jobServiceClient;
    @Mock
    private UserServiceClient userServiceClient;
    @Mock
    private InterviewMapper interviewMapper;

    private InterviewServiceImpl interviewService;

    @BeforeEach
    void setUp() {
        interviewService = new InterviewServiceImpl(
                resumeServiceClient,
                jobServiceClient,
                userServiceClient);
        ReflectionTestUtils.setField(interviewService, "baseMapper", interviewMapper);
    }

    @Test
    void shouldRejectInterviewWhenResumeBelongsToDifferentJob() {
        ResumeServiceClient.ResumeInfo resumeInfo = new ResumeServiceClient.ResumeInfo();
        resumeInfo.setId(1L);
        resumeInfo.setJobId(20L);
        when(resumeServiceClient.getResumeById(1L, 0)).thenReturn(Result.success(resumeInfo));

        JobServiceClient.JobInfo jobInfo = new JobServiceClient.JobInfo();
        jobInfo.setId(10L);
        when(jobServiceClient.getJobById(10L, 0)).thenReturn(Result.success(jobInfo));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> interviewService.createInterview(createRequest()));

        assertEquals(ResultCode.PARAM_ERROR.getCode(), exception.getCode());
        assertEquals("面试岗位必须与简历投递岗位一致", exception.getMessage());
        verify(userServiceClient, never()).getUserById(any(), any());
        verify(interviewMapper, never()).insert(any(Interview.class));
    }

    @Test
    void shouldRejectCreateInterviewWithResultBecausePendingHasNoResult() {
        InterviewCreateRequest request = createRequest();
        request.setInterviewResult(1);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> interviewService.createInterview(request));

        assertEquals(ResultCode.PARAM_ERROR.getCode(), exception.getCode());
        assertEquals("待面试不能设置面试结果", exception.getMessage());
        verify(resumeServiceClient, never()).getResumeById(any(), any());
        verify(interviewMapper, never()).insert(any(Interview.class));
    }

    @Test
    void shouldCreatePendingInterviewWithNullResult() {
        mockValidDependencies();
        doAnswer(invocation -> {
            Interview interview = invocation.getArgument(0);
            interview.setId(99L);
            return 1;
        }).when(interviewMapper).insert(any(Interview.class));

        interviewService.createInterview(createRequest());

        verify(interviewMapper).insert(org.mockito.ArgumentMatchers.<Interview>argThat(interview ->
                Integer.valueOf(0).equals(interview.getInterviewStatus())
                        && interview.getInterviewResult() == null));
    }

    @Test
    void shouldRejectPendingInterviewWithResultOnUpdate() {
        when(interviewMapper.selectById(1L)).thenReturn(existingInterview());
        InterviewUpdateRequest request = updateRequest(0, 1);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> interviewService.updateInterview(1L, request));

        assertEquals(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("待面试不能设置面试结果", exception.getMessage());
        verify(resumeServiceClient, never()).getResumeById(any(), any());
        verify(interviewMapper, never()).updateById(any(Interview.class));
    }

    @Test
    void shouldRejectCompletedInterviewWithoutResultOnUpdate() {
        when(interviewMapper.selectById(1L)).thenReturn(existingInterview());
        InterviewUpdateRequest request = updateRequest(1, null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> interviewService.updateInterview(1L, request));

        assertEquals(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("已面试必须设置面试结果为通过或不通过", exception.getMessage());
        verify(resumeServiceClient, never()).getResumeById(any(), any());
        verify(interviewMapper, never()).updateById(any(Interview.class));
    }

    @Test
    void shouldRejectUnknownInterviewStatusOnUpdate() {
        when(interviewMapper.selectById(1L)).thenReturn(existingInterview());
        InterviewUpdateRequest request = updateRequest(2, 1);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> interviewService.updateInterview(1L, request));

        assertEquals(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("面试状态值不正确，必须为0或1", exception.getMessage());
        verify(resumeServiceClient, never()).getResumeById(any(), any());
        verify(interviewMapper, never()).updateById(any(Interview.class));
    }

    @Test
    void shouldUpdateCompletedInterviewWithPassedResult() {
        Interview existingInterview = existingInterview();
        when(interviewMapper.selectById(1L)).thenReturn(existingInterview, existingInterview);
        mockValidDependencies();
        InterviewUpdateRequest request = updateRequest(1, 1);

        interviewService.updateInterview(1L, request);

        verify(interviewMapper).updateById(org.mockito.ArgumentMatchers.<Interview>argThat(interview ->
                Long.valueOf(1L).equals(interview.getId())
                        && Integer.valueOf(1).equals(interview.getInterviewStatus())
                        && Integer.valueOf(1).equals(interview.getInterviewResult())));
    }

    @Test
    void shouldClearResultWhenUpdatingBackToPending() {
        Interview existingInterview = existingInterview();
        existingInterview.setInterviewStatus(1);
        existingInterview.setInterviewResult(1);
        when(interviewMapper.selectById(1L)).thenReturn(existingInterview, existingInterview);
        mockValidDependencies();
        InterviewUpdateRequest request = updateRequest(0, null);

        interviewService.updateInterview(1L, request);

        verify(interviewMapper).updateById(org.mockito.ArgumentMatchers.<Interview>argThat(interview ->
                Long.valueOf(1L).equals(interview.getId())
                        && Integer.valueOf(0).equals(interview.getInterviewStatus())
                        && interview.getInterviewResult() == null));
    }

    private InterviewCreateRequest createRequest() {
        InterviewCreateRequest request = new InterviewCreateRequest();
        request.setResumeId(1L);
        request.setPositionId(10L);
        request.setInterviewerId(2L);
        request.setInterviewTime(LocalDateTime.now().plusDays(1));
        request.setInterviewLocation("会议室A");
        return request;
    }

    private InterviewUpdateRequest updateRequest(Integer status, Integer result) {
        InterviewUpdateRequest request = new InterviewUpdateRequest();
        request.setResumeId(1L);
        request.setPositionId(10L);
        request.setInterviewerId(2L);
        request.setInterviewTime(LocalDateTime.now().plusDays(1));
        request.setInterviewLocation("会议室A");
        request.setInterviewStatus(status);
        request.setInterviewResult(result);
        request.setComments("候选人表现稳定");
        return request;
    }

    private Interview existingInterview() {
        Interview interview = new Interview();
        interview.setId(1L);
        interview.setResumeId(1L);
        interview.setPositionId(10L);
        interview.setInterviewerId(2L);
        interview.setInterviewTime(LocalDateTime.now().plusDays(1));
        interview.setInterviewLocation("会议室A");
        interview.setInterviewStatus(0);
        interview.setInterviewResult(null);
        return interview;
    }

    private void mockValidDependencies() {
        ResumeServiceClient.ResumeInfo resumeInfo = new ResumeServiceClient.ResumeInfo();
        resumeInfo.setId(1L);
        resumeInfo.setJobId(10L);
        when(resumeServiceClient.getResumeById(1L, 0)).thenReturn(Result.success(resumeInfo));

        JobServiceClient.JobInfo jobInfo = new JobServiceClient.JobInfo();
        jobInfo.setId(10L);
        when(jobServiceClient.getJobById(10L, 0)).thenReturn(Result.success(jobInfo));

        UserServiceClient.UserInfo userInfo = new UserServiceClient.UserInfo();
        userInfo.setId(2L);
        userInfo.setUserType(0);
        when(userServiceClient.getUserById(2L, 0)).thenReturn(Result.success(userInfo));
    }
}
