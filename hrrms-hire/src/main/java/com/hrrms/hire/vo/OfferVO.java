package com.hrrms.hire.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 录用展示对象
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class OfferVO {

    /**
     * 录用记录ID
     */
    private Long id;

    /**
     * 面试ID
     */
    private Long offerId;

    /**
     * 应聘者姓名（通过面试ID -> 简历ID -> 简历表获取）
     */
    private String candidateName;

    /**
     * 应聘者电话（通过面试ID -> 简历ID -> 简历表获取）
     */
    private String candidatePhone;

    /**
     * 岗位名称（通过面试ID -> 岗位ID -> 岗位表获取）
     */
    private String jobTitle;

    /**
     * 部门名称（通过面试ID -> 岗位ID -> 岗位表获取）
     */
    private String departmentName;

    /**
     * 身份证号码
     */
    private String idCard;

    /**
     * 录用薪资
     */
    private BigDecimal salary;

    /**
     * 入职日期
     */
    private LocalDate startDate;

    /**
     * 录用状态：0-待确认，1-已接受，2-已拒绝
     */
    private Integer offerStatus;

    /**
     * 录用状态描述
     */
    private String offerStatusDesc;

    /**
     * 合同签署：0-未签署，1-已签署
     */
    private Integer contractSigned;

    /**
     * 合同签署描述
     */
    private String contractSignedDesc;

    /**
     * 入职材料提交：0-未提交，1-已提交
     */
    private Integer documentsSubmitted;

    /**
     * 入职材料提交描述
     */
    private String documentsSubmittedDesc;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
