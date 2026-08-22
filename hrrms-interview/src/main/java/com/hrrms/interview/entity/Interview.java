package com.hrrms.interview.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 面试实体类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@TableName("interview")
public class Interview {

    /**
     * 面试记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 简历ID（从简历表查找后显示应聘者姓名）
     */
    @TableField("resume_id")
    private Long resumeId;

    /**
     * 岗位ID（从岗位表查找后显示岗位名）
     */
    @TableField("position_id")
    private Long positionId;

    /**
     * 面试官ID（从用户表查找后显示面试官姓名和电话）
     */
    @TableField("interviewer_id")
    private Long interviewerId;

    /**
     * 面试时间
     */
    @TableField("interview_time")
    private LocalDateTime interviewTime;

    /**
     * 面试地点
     */
    @TableField("interview_location")
    private String interviewLocation;

    /**
     * 面试状态：0-待面试，1-已面试
     */
    @TableField("interview_status")
    private Integer interviewStatus;

    /**
     * 面试评价
     */
    @TableField("comments")
    private String comments;

    /**
     * 面试结果：NULL-未评定，0-不通过，1-通过
     */
    @TableField(value = "interview_result", insertStrategy = FieldStrategy.ALWAYS, updateStrategy = FieldStrategy.ALWAYS)
    private Integer interviewResult;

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
