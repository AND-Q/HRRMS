package com.hrrms.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.resume.config.FileUploadConfig;
import com.hrrms.resume.dto.ApplicationInfo;
import com.hrrms.resume.dto.ApplicationResumeBindRequest;
import com.hrrms.resume.dto.JobVO;
import com.hrrms.resume.dto.ResumeVO;
import com.hrrms.resume.dto.UserVO;
import com.hrrms.resume.entity.Resume;
import com.hrrms.resume.feign.ApplicationServiceClient;
import com.hrrms.resume.feign.JobServiceClient;
import com.hrrms.resume.feign.UserServiceClient;
import com.hrrms.resume.mapper.ResumeMapper;
import com.hrrms.resume.service.DeepSeekParserService;
import com.hrrms.resume.service.FileParserService;
import com.hrrms.resume.storage.ResumeFileStorageService;
import com.hrrms.resume.storage.StoredFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.Serializable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeServiceImplTest {

    @Mock
    private DeepSeekParserService deepSeekParserService;
    @Mock
    private FileParserService fileParserService;
    @Mock
    private ResumeFileStorageService resumeFileStorageService;
    @Mock
    private UserServiceClient userServiceClient;
    @Mock
    private JobServiceClient jobServiceClient;
    @Mock
    private ApplicationServiceClient applicationServiceClient;
    @Mock
    private ResumeMapper resumeMapper;

    private ResumeServiceImpl resumeService;

    @BeforeEach
    void setUp() {
        FileUploadConfig fileUploadConfig = new FileUploadConfig();
        fileUploadConfig.setMaxSize(10 * 1024 * 1024L);
        fileUploadConfig.setAllowedTypes(new String[]{"application/pdf"});
        fileUploadConfig.setAllowedExtensions(new String[]{".pdf"});

        resumeService = new ResumeServiceImpl(
                fileUploadConfig,
                deepSeekParserService,
                fileParserService,
                resumeFileStorageService,
                userServiceClient,
                jobServiceClient,
                applicationServiceClient);
        ReflectionTestUtils.setField(resumeService, "baseMapper", resumeMapper);
    }

    @Test
    void shouldRejectDraftJobBeforeStoringFile() throws Exception {
        mockValidCandidate();
        mockJob(SystemConstants.JobStatus.DRAFT);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resumeService.uploadResumeFile(pdfFile(), 1L, 10L));

        assertEquals(ResultCode.JOB_STATUS_ERROR.getCode(), exception.getCode());
        verify(resumeFileStorageService, never()).store(any());
    }

    @Test
    void shouldRejectClosedJobBeforeStoringFile() throws Exception {
        mockValidCandidate();
        mockJob(SystemConstants.JobStatus.CLOSED);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resumeService.uploadResumeFile(pdfFile(), 1L, 10L));

        assertEquals(ResultCode.JOB_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("岗位已关闭，无法投递", exception.getMessage());
        verify(resumeFileStorageService, never()).store(any());
    }

    @Test
    void shouldRejectDuplicateApplicationBeforeStoringFile() throws Exception {
        mockValidCandidate();
        mockJob(SystemConstants.JobStatus.PUBLISHED);
        mockApplicationWithoutResume();
        when(resumeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resumeService.uploadResumeFile(pdfFile(), 1L, 10L));

        assertEquals(ResultCode.APPLICATION_EXISTS.getCode(), exception.getCode());
        verify(resumeFileStorageService, never()).store(any());
    }

    @Test
    void shouldRejectUploadWhenApplicationDoesNotExistBeforeStoringFile() throws Exception {
        mockValidCandidate();
        mockJob(SystemConstants.JobStatus.PUBLISHED);
        when(applicationServiceClient.getByCandidateAndJob(1L, 10L, SystemConstants.UserType.HR))
                .thenReturn(Result.error(ResultCode.APPLICATION_NOT_FOUND.getCode(), "请先申请岗位后再上传简历"));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resumeService.uploadResumeFile(pdfFile(), 1L, 10L));

        assertEquals(ResultCode.APPLICATION_NOT_FOUND.getCode(), exception.getCode());
        verify(resumeFileStorageService, never()).store(any());
    }

    @Test
    void shouldRejectNonCandidateTargetUserBeforeStoringFile() throws Exception {
        UserVO hrUser = new UserVO();
        hrUser.setUserType(SystemConstants.UserType.HR);
        when(userServiceClient.getUserById(1L, SystemConstants.UserType.HR))
                .thenReturn(Result.success(hrUser));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resumeService.uploadResumeFile(pdfFile(), 1L, 10L));

        assertEquals(ResultCode.PARAM_ERROR.getCode(), exception.getCode());
        assertEquals("目标用户不是应聘者，无法上传简历", exception.getMessage());
        verify(resumeFileStorageService, never()).store(any());
        verify(jobServiceClient, never()).getJobById(any(), any());
    }

    @Test
    void shouldRejectDeletingResumeInRecruitmentFlow() throws Exception {
        Resume resume = new Resume();
        resume.setId(100L);
        resume.setCandidateId(1L);
        resume.setJobId(10L);
        when(resumeMapper.selectById(100L)).thenReturn(resume);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resumeService.deleteResume(100L));

        assertEquals(ResultCode.OPERATION_NOT_ALLOWED.getCode(), exception.getCode());
        verify(resumeFileStorageService, never()).delete(any());
        verify(resumeMapper, never()).deleteById(any(Serializable.class));
    }

    @Test
    void shouldDeleteStandaloneResumeWithoutRecruitmentReferences() throws Exception {
        Resume resume = new Resume();
        resume.setId(100L);
        resume.setFilePath("local/resume.pdf");
        when(resumeMapper.selectById(100L)).thenReturn(resume);
        when(resumeMapper.countRecruitmentReferences(100L)).thenReturn(0L);

        resumeService.deleteResume(100L);

        verify(resumeFileStorageService).delete("local/resume.pdf");
        verify(resumeMapper).deleteById(100L);
    }

    @Test
    void shouldStoreResumeForPublishedJobWithoutDuplicateApplication() throws Exception {
        mockValidCandidate();
        mockJob(SystemConstants.JobStatus.PUBLISHED);
        mockApplicationWithoutResume();
        when(resumeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(resumeFileStorageService.store(any())).thenReturn(new StoredFile("local/resume.pdf"));
        when(resumeMapper.insert(any(Resume.class))).thenAnswer(invocation -> {
            Resume resume = invocation.getArgument(0);
            resume.setId(99L);
            return 1;
        });
        when(applicationServiceClient.bindResume(any(ApplicationResumeBindRequest.class), any()))
                .thenReturn(Result.success());

        ResumeVO resumeVO = resumeService.uploadResumeFile(pdfFile(), 1L, 10L);

        assertNotNull(resumeVO);
        ArgumentCaptor<Resume> resumeCaptor = ArgumentCaptor.forClass(Resume.class);
        verify(resumeMapper).insert(resumeCaptor.capture());
        assertEquals(1L, resumeCaptor.getValue().getCandidateId());
        assertEquals(10L, resumeCaptor.getValue().getJobId());
        assertEquals("local/resume.pdf", resumeCaptor.getValue().getFilePath());

        ArgumentCaptor<ApplicationResumeBindRequest> bindCaptor =
                ArgumentCaptor.forClass(ApplicationResumeBindRequest.class);
        verify(applicationServiceClient).bindResume(bindCaptor.capture(), any());
        assertEquals(1L, bindCaptor.getValue().getCandidateId());
        assertEquals(10L, bindCaptor.getValue().getJobId());
        assertEquals(99L, bindCaptor.getValue().getResumeId());
    }

    @Test
    void shouldCleanCreatedResumeAndStoredFileWhenBindingApplicationFails() throws Exception {
        mockValidCandidate();
        mockJob(SystemConstants.JobStatus.PUBLISHED);
        mockApplicationWithoutResume();
        when(resumeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(resumeFileStorageService.store(any())).thenReturn(new StoredFile("local/resume.pdf"));
        when(resumeMapper.insert(any(Resume.class))).thenAnswer(invocation -> {
            Resume resume = invocation.getArgument(0);
            resume.setId(99L);
            return 1;
        });
        when(applicationServiceClient.bindResume(any(ApplicationResumeBindRequest.class), any()))
                .thenReturn(Result.error(ResultCode.SERVICE_UNAVAILABLE.getCode(), "申请服务无响应"));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resumeService.uploadResumeFile(pdfFile(), 1L, 10L));

        assertEquals(ResultCode.SERVICE_UNAVAILABLE.getCode(), exception.getCode());
        verify(resumeMapper).deleteById(99L);
        verify(resumeFileStorageService).delete("local/resume.pdf");
    }

    private void mockValidCandidate() {
        UserVO userVO = new UserVO();
        userVO.setUserType(SystemConstants.UserType.CANDIDATE);
        when(userServiceClient.getUserById(1L, SystemConstants.UserType.HR))
                .thenReturn(Result.success(userVO));
    }

    private void mockJob(Integer status) {
        JobVO jobVO = new JobVO();
        jobVO.setId(10L);
        jobVO.setStatus(status);
        when(jobServiceClient.getJobById(10L, SystemConstants.UserType.HR))
                .thenReturn(Result.success(jobVO));
    }

    private void mockApplicationWithoutResume() {
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.setId(88L);
        applicationInfo.setCandidateId(1L);
        applicationInfo.setJobId(10L);
        when(applicationServiceClient.getByCandidateAndJob(1L, 10L, SystemConstants.UserType.HR))
                .thenReturn(Result.success(applicationInfo));
    }

    private MockMultipartFile pdfFile() {
        return new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "resume".getBytes());
    }
}
