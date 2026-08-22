package com.hrrms.application.controller;

import com.hrrms.application.dto.ApplicationCreateRequest;
import com.hrrms.application.dto.ApplicationResumeBindRequest;
import com.hrrms.application.entity.ApplicationVO;
import com.hrrms.application.entity.JobApplication;
import com.hrrms.application.service.ApplicationService;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import org.springframework.validation.annotation.Validated;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 申请控制器
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {
    
    private final ApplicationService applicationService;

    /**
     * 创建岗位申请
     *
     * @param request 申请请求
     * @param userId 用户ID（从请求头获取）
     * @param userType 用户类型（从请求头获取）
     * @return 申请详情
     */
    @PostMapping
    public Result<ApplicationVO> createApplication(
            @Validated @RequestBody ApplicationCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        log.info("创建岗位申请请求，用户ID: {}, 用户类型: {}, 岗位ID: {}", userId, userType, request.getJobId());
        requireCandidate(userId, userType);
        return Result.success(applicationService.createApplication(userId, request.getJobId()));
    }

    /**
     * 内部接口：按候选人和岗位绑定简历
     *
     * @param request 绑定请求
     * @return 操作结果
     */
    @PutMapping("/by-candidate-job/resume")
    public Result<Void> bindResume(
            @Validated @RequestBody ApplicationResumeBindRequest request) {
        log.info("申请绑定简历请求，候选人ID: {}, 岗位ID: {}, 简历ID: {}",
                request.getCandidateId(), request.getJobId(), request.getResumeId());
        applicationService.bindResume(request.getCandidateId(), request.getJobId(), request.getResumeId());
        return Result.success();
    }

    /**
     * 内部接口：按候选人和岗位查询申请记录。
     */
    @GetMapping("/by-candidate-job")
    public Result<JobApplication> getByCandidateAndJob(
            @RequestParam("candidateId") Long candidateId,
            @RequestParam("jobId") Long jobId) {
        JobApplication application = applicationService.getApplicationByCandidateAndJob(candidateId, jobId);
        return Result.success(application);
    }
    
    /**
     * 获取申请列表
     *
     * @param userId 用户ID（从请求头获取）
     * @param userType 用户类型（从请求头获取）
     * @return 申请列表
     */
    @GetMapping
    public Result<List<ApplicationVO>> getApplicationList(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        log.info("获取申请列表请求，用户ID: {}, 用户类型: {}", userId, userType);

        // 候选人只能查看自己的申请
        if (userType == null || !SystemConstants.UserType.CANDIDATE.equals(userType) || userId == null) {
            log.warn("非候选人用户或用户ID为空，返回空结果");
            return Result.success(java.util.Collections.emptyList());
        }

        List<ApplicationVO> result = applicationService.getApplicationList(userId);
        return Result.success(result);
    }

    private void requireCandidate(Long userId, Integer userType) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户ID不能为空");
        }
        if (!SystemConstants.UserType.CANDIDATE.equals(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "权限不足，仅应聘者可操作");
        }
    }
}
