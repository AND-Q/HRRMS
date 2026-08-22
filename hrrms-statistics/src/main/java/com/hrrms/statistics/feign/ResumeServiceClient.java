package com.hrrms.statistics.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * 简历服务Feign客户端
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-resume", path = "/resumes")
public interface ResumeServiceClient {

    /**
     * 获取所有简历基本信息
     */
    @GetMapping("/all")
    Result<List<ResumeInfo>> getAllResumes(@RequestHeader("X-User-Type") Integer userType);

    /**
     * 简历信息
     */
    @Data
    class ResumeInfo {
        private Long id;
        private Long jobId;
        private String candidateName;
        private String phone;
    }
}
