package com.hrrms.application.service;

import com.hrrms.application.entity.ApplicationVO;
import com.hrrms.application.entity.JobApplication;

import java.util.List;

/**
 * 申请服务接口
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface ApplicationService {

    /**
     * 创建岗位申请
     *
     * @param candidateId 候选人ID
     * @param jobId 岗位ID
     * @return 申请详情
     */
    ApplicationVO createApplication(Long candidateId, Long jobId);

    /**
     * 按候选人和岗位绑定简历
     *
     * @param candidateId 候选人ID
     * @param jobId 岗位ID
     * @param resumeId 简历ID
     */
    void bindResume(Long candidateId, Long jobId, Long resumeId);

    /**
     * 按候选人和岗位查询申请记录。
     *
     * @param candidateId 候选人ID
     * @param jobId 岗位ID
     * @return 申请记录
     */
    JobApplication getApplicationByCandidateAndJob(Long candidateId, Long jobId);

    /**
     * 获取候选人申请列表
     *
     * @param candidateId 候选人ID
     * @return 申请列表
     */
    List<ApplicationVO> getApplicationList(Long candidateId);
}
