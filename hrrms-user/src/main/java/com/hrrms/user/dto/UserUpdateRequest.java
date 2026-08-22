package com.hrrms.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * HR更新用户请求，只开放允许前端写入的字段。
 */
@Data
public class UserUpdateRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @Pattern(regexp = "^$|^.{6,20}$", message = "密码长度在6到20个字符")
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotNull(message = "用户类型不能为空")
    @Min(value = 0, message = "用户类型值不正确")
    @Max(value = 1, message = "用户类型值不正确")
    private Integer userType;
}
