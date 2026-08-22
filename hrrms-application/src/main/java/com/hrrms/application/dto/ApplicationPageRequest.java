package com.hrrms.application.dto;

import lombok.Data;

/**
 * 申请分页查询请求
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ApplicationPageRequest {
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 页大小
     */
    private Integer pageSize = 10;
    
    /**
     * 候选人ID（由后端根据用户身份设置）
     */
    private Long candidateId;
    
    /**
     * 岗位名称（搜索条件）
     */
    private String jobTitle;
    
    /**
     * 申请状态（搜索条件）
     */
    private String status;
}