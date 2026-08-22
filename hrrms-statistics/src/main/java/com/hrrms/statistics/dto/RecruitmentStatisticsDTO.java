package com.hrrms.statistics.dto;

import lombok.Data;

import java.util.List;

/**
 * 招聘统计数据传输对象
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
public class RecruitmentStatisticsDTO {

    /**
     * 按岗位统计（核心功能）
     */
    private List<JobStatistics> jobStatistics;

    /**
     * 按岗位统计（简化版）
     */
    @Data
    public static class JobStatistics {
        /**
         * 岗位ID
         */
        private Long jobId;

        /**
         * 岗位名称
         */
        private String jobTitle;

        /**
         * 部门名称
         */
        private String departmentName;

        /**
         * 简历数量
         */
        private Long resumeCount;

        /**
         * 面试数量
         */
        private Long interviewCount;

        /**
         * 录用数量
         */
        private Long offerCount;
    }
}
