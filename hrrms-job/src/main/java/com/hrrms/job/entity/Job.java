package com.hrrms.job.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 岗位实体类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@TableName("job")
public class Job {

    /**
     * 岗位ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 岗位名称
     */
    @TableField("job_title")
    private String jobTitle;

    /**
     * 部门名称
     */
    @TableField("department_name")
    private String departmentName;

    /**
     * 岗位职责
     */
    @TableField("job_responsibilities")
    private String jobResponsibilities;

    /**
     * 岗位要求
     */
    @TableField("job_requirements")
    private String jobRequirements;

    /**
     * 工作地点
     */
    @TableField("work_location")
    private String workLocation;

    /**
     * 最低薪资
     */
    @TableField("salary_min")
    private BigDecimal salaryMin;

    /**
     * 最高薪资
     */
    @TableField("salary_max")
    private BigDecimal salaryMax;

    /**
     * 招聘人数
     */
    @TableField("recruitment_count")
    private Integer recruitmentCount;

    /**
     * 发布状态（1:草稿 2:已发布 3:已关闭）
     */
    @TableField("status")
    private Integer status;

    /**
     * 负责人ID（需要从用户表查）
     */
    @TableField("recruiter_id")
    private Long recruiterId;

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
