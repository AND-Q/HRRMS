package com.hrrms.resume.feign;

import com.hrrms.common.result.Result;
import com.hrrms.resume.config.FeignConfig;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 面试服务Feign客户端
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-interview", path = "/interviews", configuration = FeignConfig.class)
public interface InterviewServiceClient {

    /**
     * 根据简历ID获取面试信息列表
     *
     * @param resumeId 简历ID
     * @param userType 当前用户类型
     * @return 面试信息列表
     */
    @GetMapping("/by-resume/{resumeId}")
    Result<List<InterviewInfo>> getInterviewsByResumeId(
            @PathVariable("resumeId") Long resumeId,
            @RequestHeader("X-User-Type") Integer userType);

    /**
     * 根据面试ID获取面试信息
     *
     * @param id 面试ID
     * @param userType 当前用户类型
     * @return 面试信息
     */
    @GetMapping("/{id}")
    Result<InterviewInfo> getInterviewById(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Type") Integer userType);

    /**
     * 面试信息
     */
    @Data
    class InterviewInfo {
        private Long id;
        private Long resumeId;
        private Long positionId;
        private Long interviewerId;
        private LocalDateTime interviewTime;
        private String interviewLocation;
        private Integer interviewStatus;
        private String comments;
        private Integer interviewResult;
        private String interviewer;
        private String interviewerPhone;
    }
}
