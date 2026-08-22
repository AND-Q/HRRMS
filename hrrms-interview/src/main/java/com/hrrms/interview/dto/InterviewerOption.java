package com.hrrms.interview.dto;

import lombok.Data;

/**
 * 面试官选项DTO
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class InterviewerOption {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;
}
