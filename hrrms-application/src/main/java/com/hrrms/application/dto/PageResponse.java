package com.hrrms.application.dto;

import lombok.Data;

import java.util.List;

/**
 * 分页响应结果
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class PageResponse<T> {
    
    private Integer pageNum;
    private Integer pageSize;
    private Long total;
    private List<T> records;
    
    public static <T> PageResponse<T> of(Integer pageNum, Integer pageSize, Long total, List<T> records) {
        PageResponse<T> response = new PageResponse<>();
        response.pageNum = pageNum;
        response.pageSize = pageSize;
        response.total = total;
        response.records = records;
        return response;
    }
}