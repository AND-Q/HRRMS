package com.hrrms.application.service.impl;

import com.hrrms.application.entity.ApplicationVO;
import com.hrrms.application.entity.JobApplication;
import com.hrrms.application.mapper.ApplicationMapper;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

    @Mock
    private ApplicationMapper applicationMapper;

    private ApplicationServiceImpl applicationService;

    @BeforeEach
    void setUp() {
        applicationService = new ApplicationServiceImpl(applicationMapper);
    }

    @Test
    void shouldCreateApplicationForPublishedJob() {
        when(applicationMapper.selectJobStatus(10L)).thenReturn(SystemConstants.JobStatus.PUBLISHED);
        when(applicationMapper.selectByCandidateAndJob(1L, 10L)).thenReturn(null);
        when(applicationMapper.insertApplication(any(JobApplication.class))).thenAnswer(invocation -> {
            JobApplication application = invocation.getArgument(0);
            application.setId(100L);
            return 1;
        });
        when(applicationMapper.getApplicationDetailById(100L)).thenReturn(null);

        ApplicationVO applicationVO = applicationService.createApplication(1L, 10L);

        assertNotNull(applicationVO);
        assertEquals("100", applicationVO.getId());
        assertEquals(1L, applicationVO.getCandidateId());
        assertEquals(10L, applicationVO.getJobId());
        assertEquals(SystemConstants.ApplicationStatus.APPLIED, applicationVO.getStatus());

        ArgumentCaptor<JobApplication> captor = ArgumentCaptor.forClass(JobApplication.class);
        verify(applicationMapper).insertApplication(captor.capture());
        assertEquals(1L, captor.getValue().getCandidateId());
        assertEquals(10L, captor.getValue().getJobId());
        assertEquals(SystemConstants.ApplicationStatus.APPLIED, captor.getValue().getStatus());
        assertNotNull(captor.getValue().getApplyTime());
        assertNotNull(captor.getValue().getCreateTime());
        assertNotNull(captor.getValue().getUpdateTime());
    }

    @Test
    void shouldRejectDuplicateApplication() {
        when(applicationMapper.selectJobStatus(10L)).thenReturn(SystemConstants.JobStatus.PUBLISHED);
        when(applicationMapper.selectByCandidateAndJob(1L, 10L)).thenReturn(new JobApplication());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.createApplication(1L, 10L));

        assertEquals(ResultCode.APPLICATION_EXISTS.getCode(), exception.getCode());
        verify(applicationMapper, never()).insertApplication(any());
    }

    @Test
    void shouldRejectUnpublishedJob() {
        when(applicationMapper.selectJobStatus(10L)).thenReturn(SystemConstants.JobStatus.DRAFT);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.createApplication(1L, 10L));

        assertEquals(ResultCode.JOB_STATUS_ERROR.getCode(), exception.getCode());
        verify(applicationMapper, never()).selectByCandidateAndJob(any(), any());
        verify(applicationMapper, never()).insertApplication(any());
    }

    @Test
    void shouldBindResumeToExistingApplication() {
        when(applicationMapper.selectByCandidateAndJob(1L, 10L)).thenReturn(new JobApplication());
        when(applicationMapper.isResumeBelongsToCandidateJob(20L, 1L, 10L)).thenReturn(true);
        when(applicationMapper.bindResume(1L, 10L, 20L)).thenReturn(1);

        applicationService.bindResume(1L, 10L, 20L);

        verify(applicationMapper).bindResume(1L, 10L, 20L);
    }

    @Test
    void shouldRejectResumeBindingWhenApplicationMissing() {
        when(applicationMapper.isResumeBelongsToCandidateJob(20L, 1L, 10L)).thenReturn(true);
        when(applicationMapper.selectByCandidateAndJob(1L, 10L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.bindResume(1L, 10L, 20L));

        assertEquals(ResultCode.APPLICATION_NOT_FOUND.getCode(), exception.getCode());
        verify(applicationMapper, never()).bindResume(any(), any(), any());
    }

    @Test
    void shouldRejectResumeBindingWhenApplicationAlreadyBoundToDifferentResume() {
        JobApplication existing = new JobApplication();
        existing.setResumeId(99L);
        when(applicationMapper.isResumeBelongsToCandidateJob(20L, 1L, 10L)).thenReturn(true);
        when(applicationMapper.selectByCandidateAndJob(1L, 10L)).thenReturn(existing);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.bindResume(1L, 10L, 20L));

        assertEquals(ResultCode.APPLICATION_EXISTS.getCode(), exception.getCode());
        verify(applicationMapper, never()).bindResume(any(), any(), any());
    }

    @Test
    void shouldRejectResumeBindingWhenResumeDoesNotMatchApplication() {
        when(applicationMapper.isResumeBelongsToCandidateJob(20L, 1L, 10L)).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.bindResume(1L, 10L, 20L));

        assertEquals(ResultCode.PARAM_ERROR.getCode(), exception.getCode());
        verify(applicationMapper, never()).bindResume(any(), any(), any());
    }
}
