package com.hrrms.resume.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 简历数据实体类（用于AI解析）
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ResumeData {

    /**
     * 应聘者姓名
     */
    @JsonProperty("applicantName")
    private String applicantName;

    /**
     * 联系电话
     */
    @JsonProperty("phoneNumber")
    private String phoneNumber;

    /**
     * 教育背景
     */
    @JsonProperty("educationBackground")
    private String educationBackground;

    /**
     * 工作经验
     */
    @JsonProperty("workExperience")
    private String workExperience;

    /**
     * 技能描述
     */
    @JsonProperty("skills")
    private String skills;
}
