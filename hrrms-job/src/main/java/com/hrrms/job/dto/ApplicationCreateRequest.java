package com.hrrms.job.dto;

import lombok.Data;

/**
 * 岗位申请创建请求。
 */
@Data
public class ApplicationCreateRequest {

    /**
     * 岗位ID
     */
    private Long jobId;
}
