package com.hrrms.job.dto;

import com.hrrms.common.dto.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位分页查询请求
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class JobPageRequest extends PageRequest {

    /**
     * 岗位名称
     */
    private String jobTitle;

    /**
     * 部门名称
     */
    private String departmentName;

    /**
     * 工作地点
     */
    private String workLocation;

    /**
     * 状态（1:草稿 2:已发布 3:已关闭）
     */
    private Integer status;
}
