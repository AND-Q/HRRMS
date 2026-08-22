package com.hrrms.hire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 录用实体类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@TableName("offer")
public class Offer {

    /**
     * 录用记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 面试ID(根据此ID从面试表获取简历ID，根据获取的简历ID从简历表中获取应聘者的姓名和应聘者的电话)
     */
    @TableField("offer_id")
    private Long offerId;

    /**
     * 身份证号码
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 录用薪资
     */
    @TableField("salary")
    private BigDecimal salary;

    /**
     * 入职日期
     */
    @TableField("start_date")
    private LocalDate startDate;

    /**
     * 录用状态：0-待确认，1-已接受，2-已拒绝
     */
    @TableField("offer_status")
    private Integer offerStatus;

    /**
     * 合同签署：0-未签署，1-已签署
     */
    @TableField("contract_signed")
    private Integer contractSigned;

    /**
     * 入职材料提交：0-未提交，1-已提交
     */
    @TableField("documents_submitted")
    private Integer documentsSubmitted;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
