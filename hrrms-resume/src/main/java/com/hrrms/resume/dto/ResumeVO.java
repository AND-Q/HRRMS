package com.hrrms.resume.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 简历信息VO
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ResumeVO {

    /**
     * 简历ID
     */
    private Long id;

    /**
     * 应聘者ID（关联用户表）
     */
    private Long candidateId;

    /**
     * 申请的岗位ID
     */
    private Long jobId;

    /**
     * 应聘者姓名（来自AI解析）
     */
    private String candidateName;

    /**
     * 应聘者联系电话（来自AI解析）
     */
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

    /**
     * 简历文件路径
     */
    private String filePath;

    /**
     * 原始文件名
     */
    private String originalFilename;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件大小描述
     */
    private String fileSizeDesc;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 是否已解析
     */
    private Boolean isParsed;

    /**
     * 解析状态：0-未解析，1-解析中，2-解析成功，3-解析失败
     */
    private Integer parseStatus;

    /**
     * 解析状态描述
     */
    private String parseStatusDesc;

    /**
     * 文件 SHA-256（解析缓存键）
     */
    private String fileSha256;

    /**
     * 最高学历（结构化解析结果）
     */
    private String highestDegree;

    /**
     * 工作年限（结构化解析结果）
     */
    private Double yearsOfExperience;

    /**
     * 归一化技能列表
     */
    private List<String> normalizedSkills;

    /**
     * 结构化简历数据
     */
    private ResumeData structuredData;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
