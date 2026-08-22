package com.hrrms.job.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 岗位申请创建结果。
 */
@Data
public class ApplicationApplyResponse {

    private String id;

    private Long candidateId;

    private Long jobId;

    private Long resumeId;

    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;
}
