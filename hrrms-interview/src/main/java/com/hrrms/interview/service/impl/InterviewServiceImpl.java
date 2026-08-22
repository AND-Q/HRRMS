package com.hrrms.interview.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.interview.dto.InterviewCreateRequest;
import com.hrrms.interview.dto.InterviewPageRequest;
import com.hrrms.interview.dto.InterviewUpdateRequest;
import com.hrrms.interview.dto.InterviewVO;
import com.hrrms.interview.dto.InterviewerOption;
import com.hrrms.interview.entity.Interview;

import com.hrrms.interview.feign.JobServiceClient;
import com.hrrms.interview.feign.ResumeServiceClient;
import com.hrrms.interview.feign.UserServiceClient;
import com.hrrms.interview.mapper.InterviewMapper;
import com.hrrms.interview.service.InterviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 面试服务实现类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewServiceImpl extends ServiceImpl<InterviewMapper, Interview> implements InterviewService {
    //feign
    private final ResumeServiceClient resumeServiceClient;
    private final JobServiceClient jobServiceClient;
    private final UserServiceClient userServiceClient;


    @Override
    public InterviewVO createInterview(InterviewCreateRequest createRequest) {
        if (createRequest.getInterviewResult() != null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "待面试不能设置面试结果");
        }

        // 验证简历是否存在
        ResumeServiceClient.ResumeInfo resumeInfo = validateResumeExists(createRequest.getResumeId());

        // 验证职位是否存在
        validateJobExists(createRequest.getPositionId());

        validateResumePosition(resumeInfo, createRequest.getPositionId());

        // 验证面试官是否存在
        validateInterviewerExists(createRequest.getInterviewerId());

        Interview interview = new Interview();
        BeanUtil.copyProperties(createRequest, interview);
        interview.setInterviewStatus(SystemConstants.InterviewStatus.PENDING); // 默认待面试
        interview.setInterviewResult(null);

        baseMapper.insert(interview);
        log.info("创建面试记录成功: 简历ID={}, 职位ID={}, 面试官ID={}",
                createRequest.getResumeId(), createRequest.getPositionId(), createRequest.getInterviewerId());

        // 申请服务已删除，不再关联面试
        log.info("面试创建成功，申请服务已删除: 简历ID={}, 面试ID={}", createRequest.getResumeId(), interview.getId());

        return convertToVO(interview);
    }

    @Override
    public InterviewVO updateInterview(Long id, InterviewUpdateRequest updateRequest) {
        Interview existingInterview = baseMapper.selectById(id);
        if (existingInterview == null) {
            throw new BusinessException(ResultCode.INTERVIEW_NOT_FOUND);
        }
        validateInterviewState(updateRequest.getInterviewStatus(), updateRequest.getInterviewResult());

        // 验证简历是否存在
        ResumeServiceClient.ResumeInfo resumeInfo = validateResumeExists(updateRequest.getResumeId());

        // 验证职位是否存在
        validateJobExists(updateRequest.getPositionId());

        validateResumePosition(resumeInfo, updateRequest.getPositionId());

        // 验证面试官是否存在
        validateInterviewerExists(updateRequest.getInterviewerId());

        Interview interview = new Interview();
        BeanUtil.copyProperties(updateRequest, interview);
        interview.setId(id);

        baseMapper.updateById(interview);
        log.info("更新面试记录成功: {}", id);

        // 重新查询返回完整信息
        Interview updatedInterview = baseMapper.selectById(id);
        return convertToVO(updatedInterview);
    }

    @Override
    public InterviewVO getInterviewById(Long id) {
        Interview interview = baseMapper.selectById(id);
        if (interview == null) {
            throw new BusinessException(ResultCode.INTERVIEW_NOT_FOUND);
        }
        return convertToVO(interview);
    }

    @Override
    public PageResponse<InterviewVO> getInterviewList(InterviewPageRequest pageRequest) {
        validateInterviewQueryState(pageRequest.getInterviewStatus(), pageRequest.getInterviewResult());
        LambdaQueryWrapper<Interview> queryWrapper = new LambdaQueryWrapper<>();

        // 应聘者姓名搜索（注意：这里需要通过简历服务查询，暂时先注释）
        // TODO: 通过Feign调用简历服务根据姓名获取简历ID列表，然后用IN查询
        // if (StrUtil.isNotBlank(pageRequest.getCandidateName())) {
        //     // 调用简历服务获取匹配的简历ID列表
        //     // queryWrapper.in(Interview::getResumeId, resumeIds);
        // }

        // 面试官搜索（注意：这里需要通过用户服务查询，暂时先注释）
        // TODO: 通过Feign调用用户服务根据姓名获取用户ID列表，然后用IN查询
        // if (StrUtil.isNotBlank(pageRequest.getInterviewer())) {
        //     // 调用用户服务获取匹配的用户ID列表
        //     // queryWrapper.in(Interview::getInterviewerId, userIds);
        // }

        // 面试地点搜索
        if (StrUtil.isNotBlank(pageRequest.getInterviewLocation())) {
            queryWrapper.like(Interview::getInterviewLocation, pageRequest.getInterviewLocation());
        }

        // 面试状态搜索
        if (pageRequest.getInterviewStatus() != null) {
            queryWrapper.eq(Interview::getInterviewStatus, pageRequest.getInterviewStatus());
        }

        // 面试结果搜索
        if (pageRequest.getInterviewResult() != null) {
            queryWrapper.eq(Interview::getInterviewResult, pageRequest.getInterviewResult());
        }

        // 关键词搜索（注意：面试官信息现在通过ID关联，无法直接搜索姓名）
        if (StrUtil.isNotBlank(pageRequest.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                .like(Interview::getInterviewLocation, pageRequest.getKeyword())
                .or().like(Interview::getComments, pageRequest.getKeyword())
            );
        }

        // 排序
        if (StrUtil.isNotBlank(pageRequest.getOrderBy())) {
            if ("desc".equalsIgnoreCase(pageRequest.getOrderDirection())) {
                queryWrapper.orderByDesc(Interview::getId);
            } else {
                queryWrapper.orderByAsc(Interview::getId);
            }
        } else {
            queryWrapper.orderByDesc(Interview::getCreateTime);
        }

        // 分页查询
        Page<Interview> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        IPage<Interview> interviewPage = baseMapper.selectPage(page, queryWrapper);

        // 转换为VO
        List<InterviewVO> interviewVOList = interviewPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResponse.of(
                pageRequest.getPageNum(),
                pageRequest.getPageSize(),
                interviewPage.getTotal(),
                interviewVOList
        );
    }

    @Override
    public void deleteInterview(Long id) {
        Interview interview = baseMapper.selectById(id);
        if (interview == null) {
            throw new BusinessException(ResultCode.INTERVIEW_NOT_FOUND);
        }

        throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED.getCode(),
                "面试记录属于招聘历史，禁止物理删除");
    }



    @Override
    public InterviewVO convertToVO(Interview interview) {
        InterviewVO interviewVO = BeanUtil.copyProperties(interview, InterviewVO.class);
        
        // 设置面试状态描述
        interviewVO.setInterviewStatusDesc(getInterviewStatusDesc(interview.getInterviewStatus()));
        
        // 设置面试结果描述
        interviewVO.setInterviewResultDesc(getInterviewResultDesc(interview.getInterviewResult()));
        
        // 获取应聘者信息
        try {
            Result<ResumeServiceClient.ResumeInfo> resumeResult = resumeServiceClient.getResumeById(interview.getResumeId(), 0);
            if (resumeResult.isSuccess() && resumeResult.getData() != null) {
                ResumeServiceClient.ResumeInfo resumeInfo = resumeResult.getData();
                interviewVO.setCandidateName(resumeInfo.getCandidateName());
                interviewVO.setCandidatePhone(resumeInfo.getPhone());
            }
        } catch (Exception e) {
            log.warn("获取简历信息失败: {}", interview.getResumeId(), e);
        }
        
        // 获取职位信息
        try {
            Result<JobServiceClient.JobInfo> jobResult = jobServiceClient.getJobById(interview.getPositionId(), 0);
            if (jobResult.isSuccess() && jobResult.getData() != null) {
                JobServiceClient.JobInfo jobInfo = jobResult.getData();
                interviewVO.setJobTitle(jobInfo.getJobTitle());
                interviewVO.setDepartmentName(jobInfo.getDepartmentName());
            }
        } catch (Exception e) {
            log.warn("获取职位信息失败: {}", interview.getPositionId(), e);
        }

        // 获取面试官信息
        try {
            Result<UserServiceClient.UserInfo> userResult = userServiceClient.getUserById(interview.getInterviewerId(), 0);
            if (userResult.isSuccess() && userResult.getData() != null) {
                UserServiceClient.UserInfo userInfo = userResult.getData();
                interviewVO.setInterviewer(userInfo.getName());
                interviewVO.setInterviewerPhone(userInfo.getPhone());
            }
        } catch (Exception e) {
            log.warn("获取面试官信息失败: {}", interview.getInterviewerId(), e);
        }

        return interviewVO;
    }

    /**
     * 验证简历是否存在
     */
    private ResumeServiceClient.ResumeInfo validateResumeExists(Long resumeId) {
        try {
            Result<ResumeServiceClient.ResumeInfo> result = resumeServiceClient.getResumeById(resumeId, 0);
            if (!result.isSuccess() || result.getData() == null) {
                throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
            }
            return result.getData();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("验证简历存在性失败: {}", resumeId, e);
            throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
        }
    }

    /**
     * 验证面试岗位与简历投递岗位一致，防止跨岗位复用简历破坏申请链路。
     */
    private void validateResumePosition(ResumeServiceClient.ResumeInfo resumeInfo, Long positionId) {
        if (resumeInfo.getJobId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "简历未绑定申请岗位，无法安排面试");
        }
        if (!resumeInfo.getJobId().equals(positionId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "面试岗位必须与简历投递岗位一致");
        }
    }

    /**
     * 验证职位是否存在
     */
    private void validateJobExists(Long jobId) {
        try {
            Result<JobServiceClient.JobInfo> result = jobServiceClient.getJobById(jobId, 0);
            if (!result.isSuccess() || result.getData() == null) {
                throw new BusinessException(ResultCode.JOB_NOT_FOUND);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("验证职位存在性失败: {}", jobId, e);
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
    }

    /**
     * 验证面试官是否存在
     */
    private void validateInterviewerExists(Long interviewerId) {
        try {
            Result<UserServiceClient.UserInfo> result = userServiceClient.getUserById(interviewerId, 0);
            if (!result.isSuccess() || result.getData() == null) {
                throw new BusinessException(ResultCode.USER_NOT_FOUND);
            }
            // 验证是否为HR用户
            UserServiceClient.UserInfo userInfo = result.getData();
            if (userInfo.getUserType() == null || !userInfo.getUserType().equals(0)) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "面试官必须是HR用户");
            }
        } catch (Exception e) {
            log.error("验证面试官存在性失败: {}", interviewerId, e);
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
    }

    /**
     * 面试状态机：待面试不能有结果，已面试必须给出通过/不通过。
     */
    private void validateInterviewState(Integer interviewStatus, Integer interviewResult) {
        if (!SystemConstants.InterviewStatus.PENDING.equals(interviewStatus)
                && !SystemConstants.InterviewStatus.COMPLETED.equals(interviewStatus)) {
            throw new BusinessException(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), "面试状态值不正确，必须为0或1");
        }
        if (SystemConstants.InterviewStatus.PENDING.equals(interviewStatus)) {
            if (interviewResult != null) {
                throw new BusinessException(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), "待面试不能设置面试结果");
            }
            return;
        }
        if (!SystemConstants.InterviewResult.FAILED.equals(interviewResult)
                && !SystemConstants.InterviewResult.PASSED.equals(interviewResult)) {
            throw new BusinessException(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), "已面试必须设置面试结果为通过或不通过");
        }
    }

    /**
     * 查询参数也不能表达非法状态组合，避免继续把待面试记录按不通过筛选。
     */
    private void validateInterviewQueryState(Integer interviewStatus, Integer interviewResult) {
        if (interviewStatus != null
                && !SystemConstants.InterviewStatus.PENDING.equals(interviewStatus)
                && !SystemConstants.InterviewStatus.COMPLETED.equals(interviewStatus)) {
            throw new BusinessException(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), "面试状态值不正确，必须为0或1");
        }
        if (interviewResult != null
                && !SystemConstants.InterviewResult.FAILED.equals(interviewResult)
                && !SystemConstants.InterviewResult.PASSED.equals(interviewResult)) {
            throw new BusinessException(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), "面试结果值不正确，必须为0或1");
        }
        if (SystemConstants.InterviewStatus.PENDING.equals(interviewStatus) && interviewResult != null) {
            throw new BusinessException(ResultCode.INTERVIEW_STATUS_ERROR.getCode(), "待面试不能按面试结果筛选");
        }
    }

    /**
     * 获取面试状态描述
     */
    private String getInterviewStatusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待面试";
            case 1:
                return "已面试";
            default:
                return "未知";
        }
    }

    /**
     * 获取面试结果描述
     */
    private String getInterviewResultDesc(Integer result) {
        if (result == null) {
            return "未评定";
        }
        switch (result) {
            case 0:
                return "不通过";
            case 1:
                return "通过";
            default:
                return "未评定";
        }
    }

    @Override
    public List<InterviewerOption> getHRUsers() {
        try {
            // 通过Feign调用用户服务获取HR用户列表
            Result<List<UserServiceClient.UserInfo>> result = userServiceClient.getHRUserList(0);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData().stream()
                        .map(user -> {
                            InterviewerOption option = new InterviewerOption();
                            option.setId(user.getId());
                            option.setName(user.getName());
                            option.setPhone(user.getPhone());
                            return option;
                        })
                        .collect(Collectors.toList());
            } else {
                log.warn("获取HR用户列表失败: {}", result.getMessage());
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("获取HR用户列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<InterviewVO> getInterviewsByResumeId(Long resumeId) {
        log.info("根据简历ID获取面试信息: resumeId={}", resumeId);

        if (resumeId == null) {
            return new ArrayList<>();
        }

        // 查询该简历的所有面试记录
        LambdaQueryWrapper<Interview> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Interview::getResumeId, resumeId);
        queryWrapper.orderByDesc(Interview::getCreateTime); // 按创建时间倒序

        List<Interview> interviews = baseMapper.selectList(queryWrapper);

        // 转换为VO对象
        List<InterviewVO> interviewVOList = interviews.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        log.info("简历ID {} 对应的面试记录数量: {}", resumeId, interviewVOList.size());
        return interviewVOList;
    }

    @Override
    public List<InterviewVO> getAllInterviews() {
        log.info("获取所有面试记录");

        // 查询所有面试记录
        List<Interview> interviews = baseMapper.selectList(null);

        // 转换为VO对象
        List<InterviewVO> interviewVOList = interviews.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        log.info("获取到 {} 个面试记录", interviewVOList.size());
        return interviewVOList;
    }
}
