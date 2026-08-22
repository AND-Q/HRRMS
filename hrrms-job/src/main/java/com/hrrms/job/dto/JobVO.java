package com.hrrms.job.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 岗位信息VO
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class JobVO {

    /**
     * 岗位ID
     */
    private Long id;

    /**
     * 岗位名称
     */
    private String jobTitle;

    /**
     * 部门名称
     */
    private String departmentName;

    /**
     * 岗位职责
     */
    private String jobResponsibilities;

    /**
     * 岗位要求
     */
    private String jobRequirements;

    /**
     * 工作地点
     */
    private String workLocation;

    /**
     * 最低薪资
     */
    private BigDecimal salaryMin;

    /**
     * 最高薪资
     */
    private BigDecimal salaryMax;

    /**
     * 薪资范围描述
     */
    private String salaryRange;

    /**
     * 招聘人数
     */
    private Integer recruitmentCount;

    /**
     * 发布状态（1:草稿 2:已发布 3:已关闭）
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 负责人ID
     */
    private Long recruiterId;

    /**
     * 负责人姓名
     */
    private String recruiterName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
