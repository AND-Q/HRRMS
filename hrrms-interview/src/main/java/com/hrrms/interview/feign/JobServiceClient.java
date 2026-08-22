package com.hrrms.interview.feign;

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
     * 根据ID获取职位信息
     *
     * @param id 职位ID
     * @param userType 用户类型
     * @return 职位信息
     */
    @GetMapping("/{id}")
    Result<JobInfo> getJobById(@PathVariable("id") Long id,
                             @RequestHeader("X-User-Type") Integer userType);

    /**
     * 职位信息DTO（用于Feign调用）
     */
    @Data
    class JobInfo {
        private Long id;
        private String jobTitle;
        private String departmentName;
        private String jobResponsibilities;
        private String jobRequirements;
        private String workLocation;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        
        public String getDepartmentName() { return departmentName; }
        public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
        
        public String getJobResponsibilities() { return jobResponsibilities; }
        public void setJobResponsibilities(String jobResponsibilities) { this.jobResponsibilities = jobResponsibilities; }
        
        public String getJobRequirements() { return jobRequirements; }
        public void setJobRequirements(String jobRequirements) { this.jobRequirements = jobRequirements; }
        
        public String getWorkLocation() { return workLocation; }
        public void setWorkLocation(String workLocation) { this.workLocation = workLocation; }
    }
}
