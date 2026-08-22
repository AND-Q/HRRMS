package com.hrrms.statistics.service.impl;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.statistics.dto.RecruitmentStatisticsDTO;
import com.hrrms.statistics.feign.HireServiceClient;
import com.hrrms.statistics.feign.InterviewServiceClient;
import com.hrrms.statistics.feign.JobServiceClient;
import com.hrrms.statistics.feign.ResumeServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceImplTest {

    @Mock
    private JobServiceClient jobServiceClient;
    @Mock
    private ResumeServiceClient resumeServiceClient;
    @Mock
    private InterviewServiceClient interviewServiceClient;
    @Mock
    private HireServiceClient hireServiceClient;

    private StatisticsServiceImpl statisticsService;

    @BeforeEach
    void setUp() {
        statisticsService = new StatisticsServiceImpl(
                jobServiceClient,
                resumeServiceClient,
                interviewServiceClient,
                hireServiceClient);
    }

    @Test
    void shouldCountResumesByJobAndOnlyAcceptedOffers() {
        when(jobServiceClient.getAllJobs(SystemConstants.UserType.HR))
                .thenReturn(Result.success(List.of(job(10L, "Java工程师"), job(20L, "测试工程师"))));
        when(resumeServiceClient.getAllResumes(SystemConstants.UserType.HR))
                .thenReturn(Result.success(List.of(resume(1L, 10L), resume(2L, 10L), resume(3L, 20L))));
        when(interviewServiceClient.getAllInterviews(SystemConstants.UserType.HR))
                .thenReturn(Result.success(List.of(
                        interview(100L, 10L),
                        interview(101L, 10L),
                        interview(102L, 20L))));
        when(hireServiceClient.getAllOffers(SystemConstants.UserType.HR))
                .thenReturn(Result.success(List.of(
                        offer(100L, SystemConstants.OfferStatus.ACCEPTED),
                        offer(101L, SystemConstants.OfferStatus.REJECTED),
                        offer(102L, SystemConstants.OfferStatus.PENDING),
                        offer(999L, SystemConstants.OfferStatus.ACCEPTED))));

        RecruitmentStatisticsDTO statistics = statisticsService.getRecruitmentProgressStatistics();

        Map<Long, RecruitmentStatisticsDTO.JobStatistics> statsByJobId = statistics.getJobStatistics().stream()
                .collect(Collectors.toMap(RecruitmentStatisticsDTO.JobStatistics::getJobId, item -> item));

        assertEquals(2L, statsByJobId.get(10L).getResumeCount());
        assertEquals(2L, statsByJobId.get(10L).getInterviewCount());
        assertEquals(1L, statsByJobId.get(10L).getOfferCount());
        assertEquals(1L, statsByJobId.get(20L).getResumeCount());
        assertEquals(1L, statsByJobId.get(20L).getInterviewCount());
        assertEquals(0L, statsByJobId.get(20L).getOfferCount());
    }

    @Test
    void shouldFailWhenRequiredDownstreamDataIsUnavailable() {
        when(jobServiceClient.getAllJobs(SystemConstants.UserType.HR))
                .thenReturn(Result.success(List.of(job(10L, "Java工程师"))));
        when(resumeServiceClient.getAllResumes(SystemConstants.UserType.HR))
                .thenReturn(Result.error(ResultCode.SERVICE_UNAVAILABLE.getCode(), "简历服务异常"));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> statisticsService.getRecruitmentProgressStatistics());

        assertEquals(ResultCode.SERVICE_UNAVAILABLE.getCode(), exception.getCode());
        assertEquals("统计所需简历信息获取失败", exception.getMessage());
    }

    private JobServiceClient.JobStatisticsInfo job(Long id, String title) {
        JobServiceClient.JobStatisticsInfo job = new JobServiceClient.JobStatisticsInfo();
        job.setId(id);
        job.setJobTitle(title);
        job.setDepartmentName("研发部");
        return job;
    }

    private ResumeServiceClient.ResumeInfo resume(Long id, Long jobId) {
        ResumeServiceClient.ResumeInfo resume = new ResumeServiceClient.ResumeInfo();
        resume.setId(id);
        resume.setJobId(jobId);
        return resume;
    }

    private InterviewServiceClient.InterviewInfo interview(Long id, Long jobId) {
        InterviewServiceClient.InterviewInfo interview = new InterviewServiceClient.InterviewInfo();
        interview.setId(id);
        interview.setPositionId(jobId);
        return interview;
    }

    private HireServiceClient.OfferInfo offer(Long interviewId, Integer status) {
        HireServiceClient.OfferInfo offer = new HireServiceClient.OfferInfo();
        offer.setOfferId(interviewId);
        offer.setOfferStatus(status);
        return offer;
    }
}
