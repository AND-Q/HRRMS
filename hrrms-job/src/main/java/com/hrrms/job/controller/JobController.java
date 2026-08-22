package com.hrrms.job.controller;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.common.utils.CommonUtil;
import com.hrrms.job.dto.JobCreateRequest;
import com.hrrms.job.dto.JobPageRequest;
import com.hrrms.job.dto.JobStatusUpdateRequest;
import com.hrrms.job.dto.JobUpdateRequest;
import com.hrrms.job.dto.JobVO;
import com.hrrms.job.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 岗位管理控制器
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    /**
     * 检查HR权限
     */
    private void checkHRPermission(Integer userType) {
        if (!SystemConstants.UserType.HR.equals(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "权限不足，仅HR可操作");
        }
    }

    /**
     * 分页查询岗位列表
     *
     * @param pageRequest 分页请求
     * @param userType 当前用户类型
     * @return 岗位列表
     */
    @GetMapping
    public Result<PageResponse<JobVO>> getJobList(
            @Validated JobPageRequest pageRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        log.info("分页查询岗位列表: {}, 用户类型: {}", pageRequest, userType);
        PageResponse<JobVO> pageResponse = jobService.getJobList(pageRequest, userType);
        return Result.success(pageResponse);
    }

    /**
     * 根据ID获取岗位信息
     *
     * @param id 岗位ID
     * @param userType 当前用户类型
     * @return 岗位信息
     */
    @GetMapping("/{id}")
    public Result<JobVO> getJobById(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        log.info("获取岗位信息: {}, 用户类型: {}", id, userType);
        JobVO jobVO = jobService.getJobById(id, userType);
        return Result.success(jobVO);
    }

    /**
     * 创建岗位（仅HR可操作）
     *
     * @param createRequest 创建请求
     * @param userType 当前用户类型
     * @param userId 当前用户ID
     * @return 岗位信息
     */
    @PostMapping
    public Result<JobVO> createJob(
            @Validated @RequestBody JobCreateRequest createRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {

        checkHRPermission(userType);

        // 验证用户ID
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户ID不能为空");
        }

        log.info("创建岗位: {}, 负责人: {}", createRequest.getJobTitle(), userId);
        JobVO jobVO = jobService.createJob(createRequest, userId);
        return Result.success("创建成功", jobVO);
    }

    /**
     * 更新岗位信息（仅HR可操作）
     *
     * @param id 岗位ID
     * @param updateRequest 更新请求
     * @param userType 当前用户类型
     * @return 岗位信息
     */
    @PutMapping("/{id}")
    public Result<JobVO> updateJob(
            @PathVariable("id") Long id,
            @Validated @RequestBody JobUpdateRequest updateRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        checkHRPermission(userType);
        
        log.info("更新岗位信息: {}", id);
        JobVO jobVO = jobService.updateJob(id, updateRequest);
        return Result.success("更新成功", jobVO);
    }

    /**
     * 删除岗位（关闭/归档，仅HR可操作）
     *
     * @param id 岗位ID
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteJob(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        checkHRPermission(userType);
        
        log.info("删除岗位: {}", id);
        jobService.deleteJob(id);
        return Result.success();
    }

    /**
     * 更新岗位状态（仅HR可操作）
     *
     * @param id 岗位ID
     * @param request 状态更新请求
     * @param userType 当前用户类型
     * @return 岗位信息
     */
    @PutMapping("/{id}/status")
    public Result<JobVO> updateJobStatus(
            @PathVariable("id") Long id,
            @Validated @RequestBody JobStatusUpdateRequest request,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("更新岗位状态: {} -> {}", id, request.getStatus());
        JobVO jobVO = jobService.updateJobStatus(id, request.getStatus());
        return Result.success("状态更新成功", jobVO);
    }

    /**
     * 申请岗位
     *
     * @param id 岗位ID
     * @param userType 当前用户类型
     * @param userId 当前用户ID
     * @return 申请结果
     */
    @PostMapping("/{id}/apply")
    public Result<String> applyJob(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {

        CommonUtil.checkCandidatePermission(userType);

        if (userId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "用户ID不能为空");
        }

        log.info("收到岗位申请请求，岗位ID: {}", id);
        String result = jobService.applyJob(id, userId);
        return Result.success(result);
    }

    /**
     * 获取所有岗位（供统计服务调用）
     *
     * @param userType 当前用户类型
     * @return 岗位列表
     */
    @GetMapping("/all")
    public Result<List<JobVO>> getAllJobs(@RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        checkHRPermission(userType);

        log.info("获取所有岗位数据（统计服务调用）");
        List<JobVO> allJobs = jobService.getAllJobs();
        return Result.success(allJobs);
    }
}
