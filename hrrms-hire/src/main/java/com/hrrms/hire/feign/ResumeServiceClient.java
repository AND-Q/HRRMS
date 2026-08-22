package com.hrrms.hire.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 简历服务Feign客户端
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-resume", path = "/resumes")
public interface ResumeServiceClient {

    /**
     * 根据简历ID获取简历信息
     */
    @GetMapping("/{id}")
    Result<ResumeInfo> getResumeById(@PathVariable("id") Long id, 
                                   @RequestHeader("X-User-Type") Integer userType);

    /**
     * 简历信息
     */
    @Data
    class ResumeInfo {
        private Long id;
        private String candidateName;
        private String phone;
        private String educationBackground;
        private String workExperience;
        private String skills;
    }
}
