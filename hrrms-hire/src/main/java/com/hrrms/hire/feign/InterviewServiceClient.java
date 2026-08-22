package com.hrrms.hire.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 面试服务Feign客户端
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-interview", path = "/interviews")
public interface InterviewServiceClient {

    /**
     * 根据面试ID获取面试信息
     */
    @GetMapping("/{id}")
    Result<InterviewInfo> getInterviewById(@PathVariable("id") Long id, 
                                         @RequestHeader("X-User-Type") Integer userType);

    /**
     * 面试信息
     */
    @Data
    class InterviewInfo {
        private Long id;
        private Long resumeId;
        private Long positionId;
        private String interviewer;
        private String interviewerPhone;
        private String interviewLocation;
        private Integer interviewStatus;
        private String comments;
        private Integer interviewResult;
    }
}
