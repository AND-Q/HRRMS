package com.hrrms.resume.dto;

import lombok.Data;

/**
 * 岗位信息视图，仅用于简历服务校验投递目标。
 */
@Data
public class JobVO {

    private Long id;
    private String jobTitle;
    private Integer status;
    private String statusDesc;
}
