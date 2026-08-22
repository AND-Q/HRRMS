package com.hrrms.job.feign;

import com.hrrms.common.result.Result;
import com.hrrms.job.dto.ApplicationApplyResponse;
import com.hrrms.job.dto.ApplicationCreateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 申请服务Feign客户端。
 */
@FeignClient(name = "hrrms-application", path = "/applications")
public interface ApplicationServiceClient {

    /**
     * 创建岗位申请记录。
     */
    @PostMapping
    Result<ApplicationApplyResponse> createApplication(
            @RequestBody ApplicationCreateRequest request,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Type") Integer userType);
}
