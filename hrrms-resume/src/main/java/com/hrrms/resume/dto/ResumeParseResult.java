package com.hrrms.resume.dto;

import lombok.Data;

/**
 * 简历解析结果DTO
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ResumeParseResult {

    /**
     * 应聘者姓名
     */
    private String candidateName;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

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

    /**
     * 解析是否成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 原始解析文本
     */
    private String rawText;
}
