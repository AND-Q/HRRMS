package com.hrrms.resume.feign;

import com.hrrms.common.result.Result;
import com.hrrms.resume.config.FeignConfig;
import com.hrrms.resume.dto.ApplicationInfo;
import com.hrrms.resume.dto.ApplicationResumeBindRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 申请服务Feign客户端。
 */
@FeignClient(name = "hrrms-application", path = "/applications", configuration = FeignConfig.class)
public interface ApplicationServiceClient {

    /**
     * 按候选人和岗位查询申请记录。
     */
    @GetMapping("/by-candidate-job")
    Result<ApplicationInfo> getByCandidateAndJob(
            @RequestParam("candidateId") Long candidateId,
            @RequestParam("jobId") Long jobId,
            @RequestHeader("X-User-Type") Integer userType);

    /**
     * 上传简历成功后绑定申请记录。
     */
    @PutMapping("/by-candidate-job/resume")
    Result<Void> bindResume(
            @RequestBody ApplicationResumeBindRequest request,
            @RequestHeader("X-User-Type") Integer userType);
}
