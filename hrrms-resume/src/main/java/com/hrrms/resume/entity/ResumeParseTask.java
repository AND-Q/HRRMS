package com.hrrms.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 简历异步解析任务。
 */
@Data
@TableName("resume_parse_task")
public class ResumeParseTask {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("resume_id")
    private Long resumeId;

    @TableField("file_sha256")
    private String fileSha256;

    @TableField("status")
    private String status;

    @TableField("attempt_count")
    private Integer attemptCount;

    @TableField("max_attempts")
    private Integer maxAttempts;

    @TableField("lease_expire_at")
    private LocalDateTime leaseExpireAt;

    @TableField("next_retry_at")
    private LocalDateTime nextRetryAt;

    @TableField("cache_hit")
    private Boolean cacheHit;

    @TableField("error_code")
    private String errorCode;

    @TableField("error_message")
    private String errorMessage;

    @TableField("trace_id")
    private String traceId;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}