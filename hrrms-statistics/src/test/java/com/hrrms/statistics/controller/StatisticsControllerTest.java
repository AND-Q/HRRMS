package com.hrrms.statistics.controller;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.statistics.dto.RecruitmentStatisticsDTO;
import com.hrrms.statistics.service.StatisticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatisticsControllerTest {

    private StatisticsService statisticsService;
    private StatisticsController statisticsController;

    @BeforeEach
    void setUp() {
        statisticsService = mock(StatisticsService.class);
        statisticsController = new StatisticsController(statisticsService);
    }

    @Test
    void shouldRejectNonHrWithForbiddenBusinessException() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> statisticsController.getRecruitmentProgressStatistics(SystemConstants.UserType.CANDIDATE));

        assertEquals(ResultCode.FORBIDDEN.getCode(), exception.getCode());
        verify(statisticsService, never()).getRecruitmentProgressStatistics();
    }

    @Test
    void shouldRejectMissingUserTypeWithForbiddenBusinessException() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> statisticsController.getRecruitmentProgressStatistics(null));

        assertEquals(ResultCode.FORBIDDEN.getCode(), exception.getCode());
        verify(statisticsService, never()).getRecruitmentProgressStatistics();
    }

    @Test
    void shouldReturnStatisticsForHr() {
        RecruitmentStatisticsDTO dto = new RecruitmentStatisticsDTO();
        when(statisticsService.getRecruitmentProgressStatistics()).thenReturn(dto);

        assertEquals(dto, statisticsController
                .getRecruitmentProgressStatistics(SystemConstants.UserType.HR)
                .getData());
    }
}
