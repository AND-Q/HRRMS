package com.hrrms.resume.feign;

import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.result.Result;
import com.hrrms.resume.config.FeignConfig;
import com.hrrms.resume.dto.UserVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 用户服务Feign客户端
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-user", path = "/users", configuration = FeignConfig.class, fallback = UserServiceClientFallback.class)
public interface UserServiceClient {

    /**
     * 获取应聘者列表（用于HR上传简历时选择关联的应聘者）
     *
     * @param name 应聘者姓名（可选）
     * @param phone 应聘者电话（可选）
     * @param userType 当前用户类型
     * @return 应聘者列表
     */
    @GetMapping("/candidates")
    Result<PageResponse<UserVO>> getCandidateList(
            @RequestParam("pageNum") Integer pageNum,
            @RequestParam("pageSize") Integer pageSize,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestHeader("X-User-Type") Integer userType);

    /**
     * 根据ID获取用户信息
     * 通过 Feign 发起一个 GET 请求，去调用 用户服务（hrrms-user）
     * 中的 /users/{id} 接口，并传入 X-User-Type 请求头。
     *
     * @param id 用户ID
     * @param userType 当前用户类型
     * @return 用户信息
     */
    @GetMapping("/{id}")
    Result<UserVO> getUserById(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Type") Integer userType);
}
