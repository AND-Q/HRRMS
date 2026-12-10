package com.hrrms.resume.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 解析任务状态视图。
 */
@Data
public class ParseTaskStatusVO {

    private Long taskId;
    private Long resumeId;
    private String status;
    private Integer attemptCount;
    private Integer maxAttempts;
    private Boolean cacheHit;
    private String errorCode;
    private String errorMessage;
    private String traceId;
    private LocalDateTime updateTime;
}