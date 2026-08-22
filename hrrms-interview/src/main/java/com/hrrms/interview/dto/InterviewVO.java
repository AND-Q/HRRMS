package com.hrrms.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 面试信息VO
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class InterviewVO {

    /**
     * 面试记录ID
     */
    private Long id;

    /**
     * 简历ID
     */
    private Long resumeId;

    /**
     * 应聘者姓名（从简历表查询）
     */
    private String candidateName;

    /**
     * 应聘者电话（从简历表查询）
     */
    private String candidatePhone;

    /**
     * 岗位ID
     */
    private Long positionId;

    /**
     * 岗位名称（从岗位表查询）
     */
    private String jobTitle;

    /**
     * 部门名称（从岗位表查询）
     */
    private String departmentName;

    /**
     * 面试官ID
     */
    private Long interviewerId;

    /**
     * 面试官姓名（从用户表查询）
     */
    private String interviewer;

    /**
     * 面试官手机号（从用户表查询）
     */
    private String interviewerPhone;

    /**
     * 面试时间
     */
    private LocalDateTime interviewTime;

    /**
     * 面试地点
     */
    private String interviewLocation;

    /**
     * 面试状态：0-待面试，1-已面试
     */
    private Integer interviewStatus;

    /**
     * 面试状态描述
     */
    private String interviewStatusDesc;

    /**
     * 面试评价
     */
    private String comments;

    /**
     * 面试结果：NULL-未评定，0-不通过，1-通过
     */
    private Integer interviewResult;

    /**
     * 面试结果描述
     */
    private String interviewResultDesc;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
