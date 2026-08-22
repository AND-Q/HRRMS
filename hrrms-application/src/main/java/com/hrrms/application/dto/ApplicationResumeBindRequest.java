package com.hrrms.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 申请绑定简历请求。
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ApplicationResumeBindRequest {

    /**
     * 候选人ID
     */
    @NotNull(message = "候选人ID不能为空")
    private Long candidateId;

    /**
     * 岗位ID
     */
    @NotNull(message = "岗位ID不能为空")
    private Long jobId;

    /**
     * 简历ID
     */
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
}
