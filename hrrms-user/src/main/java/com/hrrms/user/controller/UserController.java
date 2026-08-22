package com.hrrms.user.controller;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.dto.PageRequest;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.user.dto.UserCreateRequest;
import com.hrrms.user.dto.UserUpdateRequest;
import com.hrrms.user.dto.UserVO;
import com.hrrms.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器（仅HR可访问）
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 检查用户权限
     */
    private void checkHRPermission(Integer userType) {
        if (!SystemConstants.UserType.HR.equals(userType)) {
            throw new com.hrrms.common.exception.BusinessException(ResultCode.FORBIDDEN.getCode(), "权限不足，仅HR可访问");
        }
    }

    /**
     * 分页查询用户列表
     *
     * @param pageRequest 分页请求
     * @param userType 当前用户类型
     * @return 用户列表
     */
    @GetMapping
    public Result<PageResponse<UserVO>> getUserList(
            @Validated PageRequest pageRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        checkHRPermission(userType);
        
        log.info("分页查询用户列表: {}", pageRequest);
        PageResponse<UserVO> pageResponse = userService.getUserList(pageRequest);
        return Result.success(pageResponse);
    }

    /**
     * 根据ID获取用户信息
     *
     * @param id 用户ID
     * @param userType 当前用户类型
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        checkHRPermission(userType);
        
        log.info("获取用户信息: {}", id);
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }

    /**
     * 创建用户
     *
     * @param request 创建用户请求
     * @param userType 当前用户类型
     * @return 用户信息
     */
    @PostMapping
    public Result<UserVO> createUser(
            @Validated @RequestBody UserCreateRequest request,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        checkHRPermission(userType);
        
        log.info("创建用户: {}", request.getUsername());
        UserVO userVO = userService.createUser(request);
        return Result.success("创建成功", userVO);
    }

    /**
     * 更新用户信息
     *
     * @param id 用户ID
     * @param request 更新用户请求
     * @param userType 当前用户类型
     * @return 用户信息
     */
    @PutMapping("/{id}")
    public Result<UserVO> updateUser(
            @PathVariable("id") Long id,
            @Validated @RequestBody UserUpdateRequest request,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        checkHRPermission(userType);
        
        log.info("更新用户信息: {}", id);
        UserVO userVO = userService.updateUser(id, request);
        return Result.success("更新成功", userVO);
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("删除用户: {}", id);
        userService.deleteUser(id);
        return Result.success();
    }

    /**
     * 重置用户密码
     *
     * @param id 用户ID
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @PutMapping("/{id}/reset-password")
    public Result<String> resetPassword(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("重置用户密码: {}", id);
        String temporaryPassword = userService.resetPassword(id);
        return Result.success("密码重置成功，请将临时密码告知用户并提醒尽快修改", temporaryPassword);
    }

    /**
     * 获取HR用户列表（用于下拉选择）
     *
     * @param userType 当前用户类型
     * @return HR用户列表
     */
    @GetMapping("/hr-list")
    public Result<List<UserVO>> getHRUserList(
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("获取HR用户列表");
        List<UserVO> hrUsers = userService.getHRUserList();
        return Result.success(hrUsers);
    }

    /**
     * 获取应聘者列表（用于HR上传简历时选择关联的应聘者）
     *
     * @param pageRequest 分页请求
     * @param name 应聘者姓名（可选）
     * @param phone 应聘者电话（可选）
     * @param userType 当前用户类型
     * @return 应聘者列表
     */
    @GetMapping("/candidates")
    public Result<PageResponse<UserVO>> getCandidateList(
            @Validated PageRequest pageRequest,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        checkHRPermission(userType);

        log.info("分页查询应聘者列表: pageRequest={}, name={}, phone={}", pageRequest, name, phone);
        PageResponse<UserVO> pageResponse = userService.getCandidateList(pageRequest, name, phone);
        return Result.success(pageResponse);
    }
}
