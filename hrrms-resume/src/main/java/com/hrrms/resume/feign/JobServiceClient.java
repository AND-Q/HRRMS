package com.hrrms.resume.feign;

import com.hrrms.common.result.Result;
import com.hrrms.resume.config.FeignConfig;
import com.hrrms.resume.dto.JobVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 岗位服务Feign客户端
 */
@FeignClient(name = "hrrms-job", path = "/jobs", configuration = FeignConfig.class)
public interface JobServiceClient {

    /**
     * 根据ID获取岗位信息。
     *
     * @param id 岗位ID
     * @param userType 当前用户类型
     * @return 岗位信息
     */
    @GetMapping("/{id}")
    Result<JobVO> getJobById(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Type") Integer userType);
}
