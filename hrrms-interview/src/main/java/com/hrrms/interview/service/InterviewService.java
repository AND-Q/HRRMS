package com.hrrms.interview.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.interview.dto.InterviewCreateRequest;
import com.hrrms.interview.dto.InterviewPageRequest;
import com.hrrms.interview.dto.InterviewUpdateRequest;
import com.hrrms.interview.dto.InterviewVO;
import com.hrrms.interview.dto.InterviewerOption;
import com.hrrms.interview.entity.Interview;

import java.util.List;

/**
 * 面试服务接口
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface InterviewService extends IService<Interview> {

    /**
     * 创建面试记录（仅HR可操作）
     *
     * @param createRequest 创建请求
     * @return 面试信息
     */
    InterviewVO createInterview(InterviewCreateRequest createRequest);

    /**
     * 更新面试记录（仅HR可操作）
     *
     * @param id 面试ID
     * @param updateRequest 更新请求
     * @return 面试信息
     */
    InterviewVO updateInterview(Long id, InterviewUpdateRequest updateRequest);

    /**
     * 根据ID获取面试信息（仅HR可操作）
     *
     * @param id 面试ID
     * @return 面试信息
     */
    InterviewVO getInterviewById(Long id);

    /**
     * 分页查询面试列表（仅HR可操作）
     *
     * @param pageRequest 分页请求
     * @return 面试列表
     */
    PageResponse<InterviewVO> getInterviewList(InterviewPageRequest pageRequest);

    /**
     * 删除面试记录（仅HR可操作）
     *
     * @param id 面试ID
     */
    void deleteInterview(Long id);



    /**
     * 转换为VO对象
     *
     * @param interview 面试实体
     * @return 面试VO
     */
    InterviewVO convertToVO(Interview interview);

    /**
     * 根据简历ID获取面试信息列表（供其他服务调用）
     *
     * @param resumeId 简历ID
     * @return 面试信息列表
     */
    List<InterviewVO> getInterviewsByResumeId(Long resumeId);

    /**
     * 获取所有面试记录（供统计服务调用）
     *
     * @return 所有面试记录列表
     */
    List<InterviewVO> getAllInterviews();

    /**
     * 获取HR用户列表（用于面试官选择）
     *
     * @return HR用户选项列表
     */
    List<InterviewerOption> getHRUsers();
}
