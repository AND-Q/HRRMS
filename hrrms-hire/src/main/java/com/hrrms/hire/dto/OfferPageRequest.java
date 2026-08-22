package com.hrrms.hire.dto;

import com.hrrms.common.dto.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 录用分页查询请求
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OfferPageRequest extends PageRequest {

    /**
     * 应聘者姓名
     */
    private String candidateName;

    /**
     * 应聘者电话
     */
    private String candidatePhone;

    /**
     * 岗位名称
     */
    private String jobTitle;

    /**
     * 部门名称
     */
    private String departmentName;

    /**
     * 身份证号码
     */
    private String idCard;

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
}
