package com.hrrms.resume.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 简历实体类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@TableName("resume")
public class Resume {

    /**
     * 简历ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 应聘者ID
     */
    @TableField("candidate_id")
    private Long candidateId;

    /**
     * 申请的岗位ID
     */
    @TableField("job_id")
    private Long jobId;

    /**
     * 应聘者姓名
     */
    @TableField("candidate_name")
    private String candidateName;

    /**
     * 应聘者联系电话
     */
    @TableField("phone")
    private String phone;

    /**
     * 教育背景
     */
    @TableField("education_background")
    private String educationBackground;

    /**
     * 工作经验
     */
    @TableField("work_experience")
    private String workExperience;

    /**
     * 技能描述
     */
    @TableField("skills")
    private String skills;

    /**
     * 强类型结构化解析结果 JSON
     */
    @TableField("structured_json")
    private String structuredJson;

    /**
     * 最高学历：PHD / MASTER / BACHELOR / ASSOCIATE / HIGH_SCHOOL / OTHER
     */
    @TableField("highest_degree")
    private String highestDegree;

    /**
     * 估算工作年限
     */
    @TableField("years_of_experience")
    private Double yearsOfExperience;

    /**
     * 归一化技能标签 JSON 数组
     */
    @TableField("normalized_skills")
    private String normalizedSkills;

    /**
     * 简历文件路径
     */
    @TableField("file_path")
    private String filePath;

    /**
     * 原始文件名
     */
    @TableField("original_filename")
    private String originalFilename;

    /**
     * 文件大小（字节）
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 文件类型
     */
    @TableField("file_type")
    private String fileType;

    /**
     * 文件 SHA-256 哈希，用于去重与解析复用
     */
    @TableField("file_sha256")
    private String fileSha256;

    /**
     * 是否已解析
     */
    @TableField("is_parsed")
    private Boolean isParsed;

    /**
     * 解析状态：0-未解析，1-解析中，2-解析成功，3-解析失败
     */
    @TableField("parse_status")
    private Integer parseStatus;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
