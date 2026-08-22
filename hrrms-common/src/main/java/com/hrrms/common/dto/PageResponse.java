package com.hrrms.common.dto;

import lombok.Data;

import java.util.List;

/**
 * 分页响应类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class PageResponse<T> {

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 页大小
     */
    private Integer pageSize;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Integer pages;

    /**
     * 数据列表
     */
    private List<T> list;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 构造方法
     */
    public PageResponse() {
    }

    /**
     * 构造方法
     */
    public PageResponse(Integer pageNum, Integer pageSize, Long total, List<T> list) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.list = list;
        this.pages = (int) Math.ceil((double) total / pageSize);
        this.hasNext = pageNum < pages;
        this.hasPrevious = pageNum > 1;
    }

    /**
     * 静态构造方法
     */
    public static <T> PageResponse<T> of(Integer pageNum, Integer pageSize, Long total, List<T> list) {
        return new PageResponse<>(pageNum, pageSize, total, list);
    }

    /**
     * 空分页结果
     */
    public static <T> PageResponse<T> empty(Integer pageNum, Integer pageSize) {
        return new PageResponse<>(pageNum, pageSize, 0L, List.of());
    }

    /**
     * 获取records字段（为了兼容API文档中的字段名）
     * 实际返回list字段的值
     */
    public List<T> getRecords() {
        return this.list;
    }

    /**
     * 设置records字段（为了兼容API文档中的字段名）
     * 实际设置list字段的值
     */
    public void setRecords(List<T> records) {
        this.list = records;
    }
}
