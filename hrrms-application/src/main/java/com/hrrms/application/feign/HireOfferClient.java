package com.hrrms.application.feign;

import com.hrrms.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 录用服务客户端，申请模块不得直接写offer表。
 */
@FeignClient(name = "hrrms-hire", path = "/offers")
public interface HireOfferClient {

    @PutMapping("/{id}/status")
    Result<Void> updateOfferStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType);
}
