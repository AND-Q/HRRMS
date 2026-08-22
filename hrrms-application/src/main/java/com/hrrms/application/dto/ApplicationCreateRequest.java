package com.hrrms.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建岗位申请请求。
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class ApplicationCreateRequest {

    /**
     * 岗位ID
     */
    @NotNull(message = "岗位ID不能为空")
    private Long jobId;
}
