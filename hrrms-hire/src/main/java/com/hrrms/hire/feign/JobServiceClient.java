package com.hrrms.hire.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 职位服务Feign客户端
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-job", path = "/jobs")
public interface JobServiceClient {

    /**
     * 根据职位ID获取职位信息
     */
    @GetMapping("/{id}")
    Result<JobInfo> getJobById(@PathVariable("id") Long id, 
                             @RequestHeader("X-User-Type") Integer userType);

    /**
     * 职位信息
     */
    @Data
    class JobInfo {
        private Long id;
        private String jobTitle;
        private String departmentName;
        private String jobResponsibilities;
        private String jobRequirements;
        private String workLocation;
    }
}
