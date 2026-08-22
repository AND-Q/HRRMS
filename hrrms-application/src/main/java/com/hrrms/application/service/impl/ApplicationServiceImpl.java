package com.hrrms.application.service.impl;

import com.hrrms.application.entity.ApplicationVO;
import com.hrrms.application.entity.JobApplication;
import com.hrrms.application.mapper.ApplicationMapper;
import com.hrrms.application.service.ApplicationService;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 申请服务实现类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
    
    private final ApplicationMapper applicationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApplicationVO createApplication(Long candidateId, Long jobId) {
        log.info("创建岗位申请，候选人ID: {}, 岗位ID: {}", candidateId, jobId);
        validateCandidateAndJob(candidateId, jobId);
        validateJobCanApply(jobId);

        JobApplication existing = applicationMapper.selectByCandidateAndJob(candidateId, jobId);
        if (existing != null) {
            throw new BusinessException(ResultCode.APPLICATION_EXISTS);
        }

        LocalDateTime now = LocalDateTime.now();
        JobApplication application = new JobApplication();
        application.setCandidateId(candidateId);
        application.setJobId(jobId);
        application.setStatus(SystemConstants.ApplicationStatus.APPLIED);
        application.setApplyTime(now);
        application.setCreateTime(now);
        application.setUpdateTime(now);

        try {
            int rows = applicationMapper.insertApplication(application);
            if (rows != 1) {
                throw new BusinessException(ResultCode.DATABASE_ERROR.getCode(), "创建申请记录失败");
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.APPLICATION_EXISTS, e);
        }

        ApplicationVO detail = applicationMapper.getApplicationDetailById(application.getId());
        return detail != null ? detail : toApplicationVO(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindResume(Long candidateId, Long jobId, Long resumeId) {
        log.info("绑定申请简历，候选人ID: {}, 岗位ID: {}, 简历ID: {}", candidateId, jobId, resumeId);
        validateCandidateAndJob(candidateId, jobId);
        if (resumeId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "简历ID不能为空");
        }
        if (!applicationMapper.isResumeBelongsToCandidateJob(resumeId, candidateId, jobId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "简历与候选人或岗位不匹配");
        }

        JobApplication existing = applicationMapper.selectByCandidateAndJob(candidateId, jobId);
        if (existing == null) {
            throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND);
        }
        if (existing.getResumeId() != null && !existing.getResumeId().equals(resumeId)) {
            throw new BusinessException(ResultCode.APPLICATION_EXISTS.getCode(), "该申请已绑定其他简历");
        }

        int rows = applicationMapper.bindResume(candidateId, jobId, resumeId);
        if (rows == 0) {
            throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND);
        }
    }

    @Override
    public JobApplication getApplicationByCandidateAndJob(Long candidateId, Long jobId) {
        validateCandidateAndJob(candidateId, jobId);
        JobApplication application = applicationMapper.selectByCandidateAndJob(candidateId, jobId);
        if (application == null) {
            throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND);
        }
        return application;
    }
    
    @Override
    public List<ApplicationVO> getApplicationList(Long candidateId) {
        log.info("查询候选人申请列表，候选人ID: {}", candidateId);
        if (candidateId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "候选人ID不能为空");
        }

        // 查询申请列表
        List<ApplicationVO> applications = applicationMapper.getCandidateApplications(candidateId);

        log.info("查询完成，返回 {} 条记录", applications.size());

        return applications;
    }

    private void validateCandidateAndJob(Long candidateId, Long jobId) {
        if (candidateId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "候选人ID不能为空");
        }
        if (jobId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "岗位ID不能为空");
        }
    }

    private void validateJobCanApply(Long jobId) {
        Integer jobStatus = applicationMapper.selectJobStatus(jobId);
        if (jobStatus == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        if (!SystemConstants.JobStatus.PUBLISHED.equals(jobStatus)) {
            throw new BusinessException(ResultCode.JOB_STATUS_ERROR.getCode(), "岗位未发布，无法申请");
        }
    }

    private ApplicationVO toApplicationVO(JobApplication application) {
        ApplicationVO vo = new ApplicationVO();
        vo.setId(String.valueOf(application.getId()));
        vo.setCandidateId(application.getCandidateId());
        vo.setJobId(application.getJobId());
        vo.setResumeId(application.getResumeId());
        vo.setStatus(application.getStatus());
        vo.setStatusDisplay("已申请");
        vo.setApplyTime(application.getApplyTime());
        vo.setCreateTime(application.getCreateTime());
        vo.setUpdateTime(application.getUpdateTime());
        return vo;
    }
}
