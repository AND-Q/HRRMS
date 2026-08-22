package com.hrrms.user.controller;

import com.hrrms.common.result.Result;
import com.hrrms.user.dto.LoginRequest;
import com.hrrms.user.dto.RegisterRequest;
import com.hrrms.user.dto.TokenValidationRequest;
import com.hrrms.user.dto.UserVO;
import com.hrrms.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 用户信息
     */
    @PostMapping("/login")
    public Result<UserVO> login(@Validated @RequestBody LoginRequest loginRequest) {
//        log.info("用户登录请求: {}", loginRequest.getUsername());
        UserVO userVO = userService.login(loginRequest);
        return Result.success("登录成功", userVO);
    }

    /**
     * 用户注册（仅应聘者）
     *
     * @param registerRequest 注册请求
     * @return 用户信息
     */
    @PostMapping("/register")
    public Result<UserVO> register(@Validated @RequestBody RegisterRequest registerRequest) {
//        log.info("用户注册请求: {}", registerRequest.getUsername());
        UserVO userVO = userService.register(registerRequest);
        return Result.success("注册成功", userVO);
    }

    /**
     * 获取当前用户信息
     *
     * @param userId 用户ID（从请求头获取）
     * @return 用户信息
     */
    @GetMapping("/info")
    public Result<UserVO> getUserInfo(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
//        log.info("获取用户信息请求: {}", userId);
        UserVO userVO = userService.getUserById(userId);
        return Result.success(userVO);
    }

    /**
     * 用户登出
     *
     * @return 操作结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) {
            return Result.error("用户未登录");
        }

        userService.invalidateUserTokens(userId);
        return Result.success();
    }

    /**
     * 网关内部Token状态校验
     *
     * @param request Token校验请求
     * @return Token是否仍然有效
     */
    @PostMapping("/token/validate")
    public Result<Boolean> validateToken(@Validated @RequestBody TokenValidationRequest request) {
        boolean valid = userService.validateToken(
                request.getUserId(),
                request.getUserType(),
                request.getUsername(),
                request.getTokenVersion());
        return Result.success(valid);
    }
}
