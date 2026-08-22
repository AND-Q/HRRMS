package com.hrrms.statistics.feign;

import com.hrrms.common.result.Result;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * 面试服务Feign客户端
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@FeignClient(name = "hrrms-interview", path = "/interviews")
public interface InterviewServiceClient {

    /**
     * 获取所有面试记录
     */
    @GetMapping("/all")
    Result<List<InterviewInfo>> getAllInterviews(@RequestHeader("X-User-Type") Integer userType);

    /**
     * 面试信息
     */
    @Data
    class InterviewInfo {
        private Long id;
        private Long resumeId;
        private Long positionId;
        private Integer interviewStatus;
        private Integer interviewResult;
    }
}
