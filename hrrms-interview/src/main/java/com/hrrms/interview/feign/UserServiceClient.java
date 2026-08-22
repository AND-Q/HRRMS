package com.hrrms.interview.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * 用户服务Feign客户端
 *  Feign 客户端，用于调用用户服务（hrrms-user）的接口
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-user", path = "/users")
public interface UserServiceClient {

    /**
     * 根据ID获取用户信息
     * 发起 GET /api/users/{id} 请求 返回 UserInfo
     * @param id 用户ID
     * @param userType 用户类型
     * @return 用户信息
     *
     */
    @GetMapping("/{id}")
    Result<UserInfo> getUserById(@PathVariable("id") Long id,
                               @RequestHeader("X-User-Type") Integer userType);

    /**
     * 获取HR用户列表
     *
     * @param userType 用户类型
     * @return HR用户列表
     */
    @GetMapping("/hr-list")
    Result<List<UserInfo>> getHRUserList(@RequestHeader("X-User-Type") Integer userType);

    /**
     * 用户信息（与UserVO保持一致）
     */
    @Data
    class UserInfo {
        private Long id;
        private String username;
        private String name;
        private String email;
        private String phone;
        private String avatarUrl;
        private Integer userType;
        private String userTypeDesc;
        private String createTime;
        private String updateTime;
    }
}
