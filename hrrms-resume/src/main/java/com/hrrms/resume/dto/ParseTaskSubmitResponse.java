package com.hrrms.resume.dto;

import lombok.Data;

/**
 * 异步解析任务提交响应。
 */
@Data
public class ParseTaskSubmitResponse {

    private Long taskId;
    private Long resumeId;
    private String status;
    private boolean reused;
    private boolean cacheHit;
    private String traceId;
}