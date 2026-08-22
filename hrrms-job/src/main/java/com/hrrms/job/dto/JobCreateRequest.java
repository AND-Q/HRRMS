package com.hrrms.job.dto;

import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 岗位创建请求DTO
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class JobCreateRequest {

    /**
     * 岗位名称
     */
    @NotBlank(message = "岗位名称不能为空")
    private String jobTitle;

    /**
     * 部门名称
     */
    @NotBlank(message = "部门名称不能为空")
    private String departmentName;

    /**
     * 岗位职责
     */
    @NotBlank(message = "岗位职责不能为空")
    private String jobResponsibilities;

    /**
     * 岗位要求
     */
    @NotBlank(message = "岗位要求不能为空")
    private String jobRequirements;

    /**
     * 工作地点
     */
    @NotBlank(message = "工作地点不能为空")
    private String workLocation;

    /**
     * 最低薪资
     */
    @DecimalMin(value = "0", message = "最低薪资不能小于0")
    private BigDecimal salaryMin;

    /**
     * 最高薪资
     */
    @DecimalMin(value = "0", message = "最高薪资不能小于0")
    private BigDecimal salaryMax;

    /**
     * 招聘人数
     */
    @NotNull(message = "招聘人数不能为空")
    @Positive(message = "招聘人数必须大于0")
    private Integer recruitmentCount;

    /**
     * 发布状态（1:草稿 2:已发布 3:已关闭）
     */
    @NotNull(message = "发布状态不能为空")
    @Min(value = 1, message = "发布状态值必须在1-3范围内")
    @Max(value = 3, message = "发布状态值必须在1-3范围内")
    private Integer status = 1; // 默认为草稿状态
}
