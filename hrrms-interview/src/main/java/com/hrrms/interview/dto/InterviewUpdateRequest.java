package com.hrrms.interview.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 面试更新请求DTO
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class InterviewUpdateRequest {

    /**
     * 简历ID
     */
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;

    /**
     * 岗位ID
     */
    @NotNull(message = "岗位ID不能为空")
    private Long positionId;

    /**
     * 面试官ID
     */
    @NotNull(message = "面试官ID不能为空")
    private Long interviewerId;

    /**
     * 面试时间
     */
    @NotNull(message = "面试时间不能为空")
    private LocalDateTime interviewTime;

    /**
     * 面试地点
     */
    @NotBlank(message = "面试地点不能为空")
    private String interviewLocation;

    /**
     * 面试状态：0-待面试，1-已面试
     */
    @NotNull(message = "面试状态不能为空")
    private Integer interviewStatus;

    /**
     * 面试评价
     */
    private String comments;

    /**
     * 面试结果：NULL-未评定，0-不通过，1-通过；待面试必须为空
     */
    private Integer interviewResult;
}
