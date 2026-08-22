package com.hrrms.statistics.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * 录用服务Feign客户端
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-hire", path = "/offers")
public interface HireServiceClient {

    /**
     * 获取所有录用记录
     */
    @GetMapping("/all")
    Result<List<OfferInfo>> getAllOffers(@RequestHeader("X-User-Type") Integer userType);

    /**
     * 录用信息
     */
    @Data
    class OfferInfo {
        private Long id;
        private Long offerId; // 面试ID
        private Integer offerStatus;
    }
}
