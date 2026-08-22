package com.hrrms.resume.dto;

import lombok.Data;

/**
 * 绑定申请与简历的请求。
 */
@Data
public class ApplicationResumeBindRequest {

    private Long candidateId;

    private Long jobId;

    private Long resumeId;
}
