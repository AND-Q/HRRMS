package com.hrrms.interview.controller;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.result.Result;
import com.hrrms.interview.dto.InterviewCreateRequest;
import com.hrrms.interview.dto.InterviewPageRequest;
import com.hrrms.interview.dto.InterviewUpdateRequest;
import com.hrrms.interview.dto.InterviewVO;
import com.hrrms.interview.dto.InterviewerOption;
import com.hrrms.interview.service.InterviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 面试管理控制器（仅HR可访问）
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    /**
     * 检查HR权限
     */
    private void checkHRPermission(Integer userType) {
        if (!SystemConstants.UserType.HR.equals(userType)) {
            throw new com.hrrms.common.exception.BusinessException(com.hrrms.common.result.ResultCode.FORBIDDEN.getCode(), "权限不足，仅HR可操作");
        }
    }

    /**
     * 分页查询面试列表
     *
     * @param pageRequest 分页请求
     * @param userType 当前用户类型
     * @return 面试列表
     */
    @GetMapping
    public Result<PageResponse<InterviewVO>> getInterviewList(
            @Validated InterviewPageRequest pageRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("分页查询面试列表: {}", pageRequest);
        PageResponse<InterviewVO> pageResponse = interviewService.getInterviewList(pageRequest);
        return Result.success(pageResponse);
    }

    /**
     * 根据ID获取面试信息
     *
     * @param id 面试ID
     * @param userType 当前用户类型
     * @return 面试信息
     */
    @GetMapping("/{id}")
    public Result<InterviewVO> getInterviewById(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("获取面试信息: {}", id);
        InterviewVO interviewVO = interviewService.getInterviewById(id);
        return Result.success(interviewVO);
    }

    /**
     * 创建面试记录
     *
     * @param createRequest 创建请求
     * @param userType 当前用户类型
     * @return 面试信息
     */
    @PostMapping
    public Result<InterviewVO> createInterview(
            @Validated @RequestBody InterviewCreateRequest createRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        checkHRPermission(userType);
        
        log.info("创建面试记录: 简历ID={}, 职位ID={}", createRequest.getResumeId(), createRequest.getPositionId());
        InterviewVO interviewVO = interviewService.createInterview(createRequest);
        return Result.success("创建成功", interviewVO);
    }

    /**
     * 更新面试记录
     *
     * @param id 面试ID
     * @param updateRequest 更新请求
     * @param userType 当前用户类型
     * @return 面试信息
     */
    @PutMapping("/{id}")
    public Result<InterviewVO> updateInterview(
            @PathVariable("id") Long id,
            @Validated @RequestBody InterviewUpdateRequest updateRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("更新面试记录: {}", id);
        InterviewVO interviewVO = interviewService.updateInterview(id, updateRequest);
        return Result.success("更新成功", interviewVO);
    }

    /**
     * 删除面试记录
     *
     * @param id 面试ID
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteInterview(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("删除面试记录: {}", id);
        interviewService.deleteInterview(id);
        return Result.success();
    }

    /**
     * 获取HR用户列表（用于面试官选择）
     *
     * @param userType 当前用户类型
     * @return HR用户列表
     */
    @GetMapping("/hr-users")
    public Result<List<InterviewerOption>> getHRUsers(
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("获取HR用户列表");
        List<InterviewerOption> hrUsers = interviewService.getHRUsers();
        return Result.success(hrUsers);
    }

    /**
     * 根据简历ID获取面试信息列表（供其他服务调用）
     *
     * @param resumeId 简历ID
     * @param userType 当前用户类型
     * @return 面试信息列表
     */
    @GetMapping("/by-resume/{resumeId}")
    public Result<List<InterviewVO>> getInterviewsByResumeId(
            @PathVariable("resumeId") Long resumeId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        log.info("根据简历ID获取面试信息: resumeId={}", resumeId);
        List<InterviewVO> interviews = interviewService.getInterviewsByResumeId(resumeId);
        return Result.success(interviews);
    }

    /**
     * 获取所有面试记录（供统计服务调用）
     *
     * @param userType 当前用户类型
     * @return 面试记录列表
     */
    @GetMapping("/all")
    public Result<List<InterviewVO>> getAllInterviews(@RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        checkHRPermission(userType);

        log.info("获取所有面试记录（统计服务调用）");
        List<InterviewVO> allInterviews = interviewService.getAllInterviews();
        return Result.success(allInterviews);
    }
}
