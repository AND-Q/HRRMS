package com.hrrms.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单次 LLM 调用可观测日志。
 */
@Data
@TableName("llm_call_log")
public class LlmCallLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("trace_id")
    private String traceId;

    @TableField("task_id")
    private Long taskId;

    @TableField("resume_id")
    private Long resumeId;

    @TableField("scene")
    private String scene;

    @TableField("prompt_version")
    private String promptVersion;

    @TableField("model")
    private String model;

    @TableField("input_tokens")
    private Integer inputTokens;

    @TableField("output_tokens")
    private Integer outputTokens;

    @TableField("total_tokens")
    private Integer totalTokens;

    @TableField("latency_ms")
    private Long latencyMs;

    @TableField("repair_attempt")
    private Integer repairAttempt;

    @TableField("success")
    private Boolean success;

    @TableField("error_type")
    private String errorType;

    @TableField("error_message")
    private String errorMessage;

    @TableField("create_time")
    private LocalDateTime createTime;
}