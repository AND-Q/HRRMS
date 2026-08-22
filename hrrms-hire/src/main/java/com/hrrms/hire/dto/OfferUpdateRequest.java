package com.hrrms.hire.dto;

import lombok.Data;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 录用更新请求
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class OfferUpdateRequest {

    /**
     * 录用记录ID
     */
    @NotNull(message = "录用记录ID不能为空")
    private Long id;

    /**
     * 身份证号码
     */
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$", 
             message = "身份证号码格式不正确")
    private String idCard;

    /**
     * 录用薪资
     */
    @DecimalMin(value = "0.01", message = "录用薪资必须大于0")
    private BigDecimal salary;

    /**
     * 入职日期
     */
    private LocalDate startDate;

    /**
     * 录用状态：0-待确认，1-已接受，2-已拒绝
     */
    @Min(value = 0, message = "录用状态值不正确")
    @Max(value = 2, message = "录用状态值不正确")
    private Integer offerStatus;

    /**
     * 合同签署：0-未签署，1-已签署
     */
    @Min(value = 0, message = "合同签署状态值不正确")
    @Max(value = 1, message = "合同签署状态值不正确")
    private Integer contractSigned;

    /**
     * 入职材料提交：0-未提交，1-已提交
     */
    @Min(value = 0, message = "入职材料提交状态值不正确")
    @Max(value = 1, message = "入职材料提交状态值不正确")
    private Integer documentsSubmitted;
}
