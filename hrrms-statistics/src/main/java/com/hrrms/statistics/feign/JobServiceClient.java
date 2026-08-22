package com.hrrms.statistics.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * 职位服务Feign客户端
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-job", path = "/jobs")
public interface JobServiceClient {

    /**
     * 获取所有职位基本信息
     */
    @GetMapping("/all")
    Result<List<JobStatisticsInfo>> getAllJobs(@RequestHeader("X-User-Type") Integer userType);

    /**
     * 职位统计信息
     */
    @Data
    class JobStatisticsInfo {
        private Long id;
        private String jobTitle;
        private String departmentName;
        private Integer status;
    }
}
