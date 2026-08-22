package com.hrrms.resume.feign;

import com.hrrms.common.result.Result;
import com.hrrms.resume.config.FeignConfig;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 录用服务Feign客户端
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-hire", path = "/offers", configuration = FeignConfig.class)
public interface HireServiceClient {

    /**
     * 根据面试ID获取录用信息
     *
     * @param interviewId 面试ID
     * @param userType 当前用户类型
     * @return 录用信息
     */
    @GetMapping("/by-interview/{interviewId}")
    Result<OfferInfo> getOfferByInterviewId(
            @PathVariable("interviewId") Long interviewId,
            @RequestHeader("X-User-Type") Integer userType);

    /**
     * 根据录用ID获取录用信息
     *
     * @param id 录用ID
     * @param userType 当前用户类型
     * @return 录用信息
     */
    @GetMapping("/{id}")
    Result<OfferInfo> getOfferById(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Type") Integer userType);

    /**
     * 录用信息
     */
    @Data
    class OfferInfo {
        private Long id;
        private Long offerId; // 面试ID
        private String idCard;
        private BigDecimal salary;
        private LocalDate startDate;
        private Integer offerStatus;
        private Integer contractSigned;
        private Integer documentsSubmitted;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
    }
}
