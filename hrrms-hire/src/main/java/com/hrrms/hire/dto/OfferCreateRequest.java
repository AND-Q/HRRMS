package com.hrrms.hire.dto;

import lombok.Data;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 录用创建请求
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class OfferCreateRequest {

    /**
     * 面试ID
     */
    @NotNull(message = "面试ID不能为空")
    private Long offerId;

    /**
     * 身份证号码
     */
    @NotBlank(message = "身份证号码不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$", 
             message = "身份证号码格式不正确")
    private String idCard;

    /**
     * 录用薪资
     */
    @NotNull(message = "录用薪资不能为空")
    @DecimalMin(value = "0.01", message = "录用薪资必须大于0")
    private BigDecimal salary;

    /**
     * 入职日期
     */
    @NotNull(message = "入职日期不能为空")
    @Future(message = "入职日期必须是未来日期")
    private LocalDate startDate;
}
