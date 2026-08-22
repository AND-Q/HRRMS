package com.hrrms.application.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 申请详情视图对象
 * 对应数据库视图 v_application_detail
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ApplicationVO {
    
    /**
     * 申请ID（虚拟ID）
     */
    private String id;
    
    /**
     * 候选人ID
     */
    private Long candidateId;
    
    /**
     * 候选人姓名
     */
    private String candidateName;
    
    /**
     * 岗位ID
     */
    private Long jobId;    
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
     * 申请状态
     */
    private String status;
    
    /**
     * 状态显示文本
     */
    private String statusDisplay;
    
    /**
     * 申请时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;
    
    /**
     * 面试时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime interviewTime;    
    /**
     * 入职日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    /**
     * 简历ID
     */
    private Long resumeId;
    
    /**
     * 面试ID
     */
    private Long interviewId;
    
    /**
     * 录用ID
     */
    private Long offerId;
    
    /**
     * 简历候选人姓名
     */
    private String resumeCandidateName;
    
    /**
     * 候选人电话
     */
    private String candidatePhone;
    
    /**
     * 教育背景
     */
    private String educationBackground;
    
    /**
     * 工作经验
     */
    private String workExperience;    
    /**
     * 技能描述
     */
    private String skills;
    
    /**
     * 面试地点
     */
    private String interviewLocation;
    
    /**
     * 面试官
     */
    private String interviewer;
    
    /**
     * 面试评价
     */
    private String comments;
    
    /**
     * 面试结果
     */
    private Integer interviewResult;
    
    /**
     * 薪资
     */
    private BigDecimal salary;
    
    /**
     * 录用状态：0-待确认，1-已接受，2-已拒绝
     */
    private Integer offerStatus;
    
    /**
     * 合同签署：0-未签署，1-已签署
     */
    private Integer contractSigned;
    
    /**
     * 入职材料提交：0-未提交，1-已提交
     */
    private Integer documentsSubmitted;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}