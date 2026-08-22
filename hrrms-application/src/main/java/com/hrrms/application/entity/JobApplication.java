package com.hrrms.application.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 岗位申请记录实体。
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@TableName("job_application")
public class JobApplication {

    /**
     * 申请ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 候选人ID
     */
    @TableField("candidate_id")
    private Long candidateId;

    /**
     * 岗位ID
     */
    @TableField("job_id")
    private Long jobId;

    /**
     * 简历ID，可在申请后绑定
     */
    @TableField("resume_id")
    private Long resumeId;

    /**
     * 申请状态
     */
    @TableField("status")
    private String status;

    /**
     * 申请时间
     */
    @TableField("apply_time")
    private LocalDateTime applyTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
