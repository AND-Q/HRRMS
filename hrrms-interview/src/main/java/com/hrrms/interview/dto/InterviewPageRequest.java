package com.hrrms.interview.dto;

import com.hrrms.common.dto.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 面试分页查询请求
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InterviewPageRequest extends PageRequest {

    /**
     * 应聘者姓名
     */
    private String candidateName;

    /**
     * 面试官姓名
     */
    private String interviewer;

    /**
     * 面试地点
     */
    private String interviewLocation;

    /**
     * 面试状态：0-待面试，1-已面试
     */
    private Integer interviewStatus;

    /**
     * 面试结果：0-不通过，1-通过
     */
    private Integer interviewResult;
}
