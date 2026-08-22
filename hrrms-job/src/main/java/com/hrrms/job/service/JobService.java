package com.hrrms.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.job.dto.JobCreateRequest;
import com.hrrms.job.dto.JobPageRequest;
import com.hrrms.job.dto.JobUpdateRequest;
import com.hrrms.job.dto.JobVO;
import com.hrrms.job.entity.Job;

import java.util.List;

/**
 * 岗位服务接口
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface JobService extends IService<Job> {

    /**
     * 创建岗位（仅HR可操作）
     *
     * @param createRequest 创建请求
     * @param recruiterId 负责人ID
     * @return 岗位信息
     */
    JobVO createJob(JobCreateRequest createRequest, Long recruiterId);

    /**
     * 更新岗位信息（仅HR可操作）
     *
     * @param id 岗位ID
     * @param updateRequest 更新请求
     * @return 岗位信息
     */
    JobVO updateJob(Long id, JobUpdateRequest updateRequest);

    /**
     * 根据ID获取岗位信息
     *
     * @param id 岗位ID
     * @param userType 用户类型（用于权限控制）
     * @return 岗位信息
     */
    JobVO getJobById(Long id, Integer userType);

    /**
     * 分页查询岗位列表
     *
     * @param pageRequest 分页请求
     * @param userType 用户类型（用于权限控制）
     * @return 岗位列表
     */
    PageResponse<JobVO> getJobList(JobPageRequest pageRequest, Integer userType);

    /**
     * 删除岗位（关闭/归档，不物理删除，仅HR可操作）
     *
     * @param id 岗位ID
     */
    void deleteJob(Long id);

    /**
     * 更新岗位状态（仅HR可操作）
     *
     * @param id 岗位ID
     * @param status 新状态
     * @return 岗位信息
     */
    JobVO updateJobStatus(Long id, Integer status);

    /**
     * 获取所有岗位（供统计服务调用）
     *
     * @return 所有岗位列表
     */
    List<JobVO> getAllJobs();

    /**
     * 转换为VO对象
     *
     * @param job 岗位实体
     * @return 岗位VO
     */
    JobVO convertToVO(Job job);

    /**
     * 申请岗位
     *
     * @param jobId 岗位ID
     * @param userId 用户ID
     * @return 申请结果消息
     */
    String applyJob(Long jobId, Long userId);
}
