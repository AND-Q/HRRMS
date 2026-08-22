package com.hrrms.job.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 岗位状态更新请求
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class JobStatusUpdateRequest {

    /**
     * 岗位状态
     * 1: 草稿
     * 2: 已发布
     * 3: 已关闭
     */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
