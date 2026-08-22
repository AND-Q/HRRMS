package com.hrrms.resume.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 简历更新请求DTO
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ResumeUpdateRequest {

    /**
     * 应聘者姓名
     */
    @NotBlank(message = "应聘者姓名不能为空")
    private String candidateName;

    /**
     * 应聘者联系电话
     */
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 教育背景
     */
    private String educationBackground;

    /**
     * 工作经验
     */
    private String workExperience;

    /**
     * 技能描述
     */
    private String skills;
}
