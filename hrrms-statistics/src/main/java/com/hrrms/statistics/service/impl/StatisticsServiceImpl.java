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
import com.hrrms.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 统计业务逻辑实现类（简化版）
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final JobServiceClient jobServiceClient;
    private final ResumeServiceClient resumeServiceClient;
    private final InterviewServiceClient interviewServiceClient;
    private final HireServiceClient hireServiceClient;

    @Override
    public RecruitmentStatisticsDTO getRecruitmentProgressStatistics() {
        log.info("开始计算招聘进度统计数据");

        RecruitmentStatisticsDTO statistics = new RecruitmentStatisticsDTO();
        List<RecruitmentStatisticsDTO.JobStatistics> jobStatsList = new ArrayList<>();

        List<JobServiceClient.JobStatisticsInfo> jobs = fetchRequired("岗位信息",
                () -> jobServiceClient.getAllJobs(SystemConstants.UserType.HR));
        log.info("获取到 {} 个岗位", jobs.size());

        List<ResumeServiceClient.ResumeInfo> resumes = fetchRequired("简历信息",
                () -> resumeServiceClient.getAllResumes(SystemConstants.UserType.HR));
        log.info("获取到 {} 份简历", resumes.size());

        List<InterviewServiceClient.InterviewInfo> interviews = fetchRequired("面试记录",
                () -> interviewServiceClient.getAllInterviews(SystemConstants.UserType.HR));
        log.info("获取到 {} 条面试记录", interviews.size());

        List<HireServiceClient.OfferInfo> offers = fetchRequired("录用记录",
                () -> hireServiceClient.getAllOffers(SystemConstants.UserType.HR));
        log.info("获取到 {} 条录用记录", offers.size());

        Map<Long, Long> resumeCountByJobId = resumes.stream()
                .filter(resume -> resume.getJobId() != null)
                .collect(Collectors.groupingBy(ResumeServiceClient.ResumeInfo::getJobId, Collectors.counting()));

        Map<Long, Long> interviewCountByJobId = interviews.stream()
                .filter(interview -> interview.getPositionId() != null)
                .collect(Collectors.groupingBy(InterviewServiceClient.InterviewInfo::getPositionId, Collectors.counting()));

        Map<Long, Long> interviewJobById = interviews.stream()
                .filter(interview -> interview.getId() != null && interview.getPositionId() != null)
                .collect(Collectors.toMap(
                        InterviewServiceClient.InterviewInfo::getId,
                        InterviewServiceClient.InterviewInfo::getPositionId,
                        (left, right) -> left
                ));

        Map<Long, Long> acceptedOfferCountByJobId = offers.stream()
                .filter(offer -> SystemConstants.OfferStatus.ACCEPTED.equals(offer.getOfferStatus()))
                .filter(offer -> offer.getOfferId() != null)
                .map(offer -> interviewJobById.get(offer.getOfferId()))
                .filter(jobId -> jobId != null)
                .collect(Collectors.groupingBy(jobId -> jobId, Collectors.counting()));

        // 统计每个岗位的数据
        for (JobServiceClient.JobStatisticsInfo job : jobs) {
            RecruitmentStatisticsDTO.JobStatistics jobStats = new RecruitmentStatisticsDTO.JobStatistics();
            jobStats.setJobId(job.getId());
            jobStats.setJobTitle(job.getJobTitle());
            jobStats.setDepartmentName(job.getDepartmentName());
            jobStats.setResumeCount(resumeCountByJobId.getOrDefault(job.getId(), 0L));
            jobStats.setInterviewCount(interviewCountByJobId.getOrDefault(job.getId(), 0L));
            jobStats.setOfferCount(acceptedOfferCountByJobId.getOrDefault(job.getId(), 0L));

            jobStatsList.add(jobStats);
            log.debug("岗位 {} 统计: 简历{}份, 面试{}人, 已接受录用{}人",
                job.getJobTitle(), jobStats.getResumeCount(), jobStats.getInterviewCount(), jobStats.getOfferCount());
        }

        statistics.setJobStatistics(jobStatsList);
        log.info("招聘进度统计计算完成，共统计 {} 个岗位", jobStatsList.size());
        return statistics;
    }

    private <T> List<T> fetchRequired(String name, Supplier<Result<List<T>>> supplier) {
        Result<List<T>> result;
        try {
            result = supplier.get();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取{}失败", name, e);
            throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(), "统计所需" + name + "获取失败");
        }

        if (result == null || result.isError() || result.getData() == null) {
            String message = result == null ? "无响应" : result.getMessage();
            log.error("获取{}失败: {}", name, message);
            throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(), "统计所需" + name + "获取失败");
        }
        return result.getData();
    }

}
