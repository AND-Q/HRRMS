package com.hrrms.interview.feign;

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
     * 根据ID获取简历信息
     *
     * @param id 简历ID
     * @param userType 用户类型
     * @return 简历信息
     */
    @GetMapping("/{id}")
    Result<ResumeInfo> getResumeById(@PathVariable("id") Long id,
                                   @RequestHeader("X-User-Type") Integer userType);

    /**
     * 简历信息DTO（用于Feign调用）
     */
    @Data
    class ResumeInfo {
        private Long id;
        private Long jobId;
        private String candidateName;
        private String phone;
        private String educationBackground;
        private String workExperience;
        private String skills;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getJobId() { return jobId; }
        public void setJobId(Long jobId) { this.jobId = jobId; }
        
        public String getCandidateName() { return candidateName; }
        public void setCandidateName(String candidateName) { this.candidateName = candidateName; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getEducationBackground() { return educationBackground; }
        public void setEducationBackground(String educationBackground) { this.educationBackground = educationBackground; }
        
        public String getWorkExperience() { return workExperience; }
        public void setWorkExperience(String workExperience) { this.workExperience = workExperience; }
        
        public String getSkills() { return skills; }
        public void setSkills(String skills) { this.skills = skills; }
    }
}
