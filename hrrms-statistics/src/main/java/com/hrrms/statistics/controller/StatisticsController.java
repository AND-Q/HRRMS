package com.hrrms.statistics.controller;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.statistics.dto.RecruitmentStatisticsDTO;
import com.hrrms.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 统计控制器（简化版）
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取招聘进度统计数据
     * 统计各岗位的简历数量、面试人数、录用人数
     */
    @GetMapping("/recruitment-progress")
    public Result<RecruitmentStatisticsDTO> getRecruitmentProgressStatistics(
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        // 权限检查：只有HR可以查看统计数据
        if (!SystemConstants.UserType.HR.equals(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "权限不足，只有HR可以查看统计数据");
        }

        RecruitmentStatisticsDTO statistics = statisticsService.getRecruitmentProgressStatistics();
        return Result.success(statistics);
    }
}
