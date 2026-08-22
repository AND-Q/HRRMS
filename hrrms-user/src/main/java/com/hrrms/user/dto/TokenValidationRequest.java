package com.hrrms.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 网关Token状态校验请求
 */
@Data
public class TokenValidationRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotNull(message = "Token版本不能为空")
    private Integer tokenVersion;
}
