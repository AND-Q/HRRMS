package com.hrrms.statistics.service;

import com.hrrms.statistics.dto.RecruitmentStatisticsDTO;

/**
 * 统计业务逻辑层
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface StatisticsService {

    /**
     * 获取招聘进度统计数据
     * 统计各岗位的简历数量、面试人数、录用人数
     */
    RecruitmentStatisticsDTO getRecruitmentProgressStatistics();
}
