package com.hrrms.job.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 用户服务Feign客户端
 */
@FeignClient(name = "hrrms-user", path = "/users")
public interface UserServiceClient {

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/{id}")
    Result<UserInfo> getUserById(@PathVariable("id") Long id,
                                 @RequestHeader("X-User-Type") Integer userType);

    @Data
    class UserInfo {
        private Long id;
        private String username;
        private String name;
        private String phone;
        private Integer userType;
    }
}
