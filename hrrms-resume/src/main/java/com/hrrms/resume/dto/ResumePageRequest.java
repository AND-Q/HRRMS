package com.hrrms.resume.dto;

import com.hrrms.common.dto.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 简历分页查询请求
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ResumePageRequest extends PageRequest {

    /**
     * 应聘者姓名
     */
    private String candidateName;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 解析状态：0-未解析，1-解析中，2-解析成功，3-解析失败
     */
    private Integer parseStatus;

    /**
     * 是否已解析
     */
    private Boolean isParsed;
}
