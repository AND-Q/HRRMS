package com.hrrms.resume.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 申请服务返回的申请摘要。
 */
@Data
public class ApplicationInfo {

    private Long id;

    private Long candidateId;

    private Long jobId;

    private Long resumeId;

    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;
}
