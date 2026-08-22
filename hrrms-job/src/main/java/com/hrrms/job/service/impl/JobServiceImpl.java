package com.hrrms.job.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.common.utils.CommonUtil;
import com.hrrms.job.dto.ApplicationApplyResponse;
import com.hrrms.job.dto.ApplicationCreateRequest;
import com.hrrms.job.dto.JobCreateRequest;
import com.hrrms.job.dto.JobPageRequest;
import com.hrrms.job.dto.JobUpdateRequest;
import com.hrrms.job.dto.JobVO;
import com.hrrms.job.entity.Job;

import com.hrrms.job.feign.ApplicationServiceClient;
import com.hrrms.job.feign.UserServiceClient;
import com.hrrms.job.mapper.JobMapper;
import com.hrrms.job.service.JobService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 岗位服务实现类
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl extends ServiceImpl<JobMapper, Job> implements JobService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final UserServiceClient userServiceClient;
    private final ApplicationServiceClient applicationServiceClient;

    @Override
    public JobVO createJob(JobCreateRequest createRequest, Long recruiterId) {
        // 验证必要参数
        if (recruiterId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "负责人ID不能为空");
        }
        validateStatus(createRequest.getStatus());
        validateSalaryRange(createRequest.getSalaryMin(), createRequest.getSalaryMax());

        Job job = new Job();
        BeanUtil.copyProperties(createRequest, job);
        job.setRecruiterId(recruiterId);

        baseMapper.insert(job);
        log.info("创建岗位成功: {}", job.getJobTitle());
        return convertToVO(job);
    }

    @Override
    public JobVO updateJob(Long id, JobUpdateRequest updateRequest) {
        Job existingJob = baseMapper.selectById(id);
        if (existingJob == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        validateStatus(updateRequest.getStatus());
        validateSalaryRange(updateRequest.getSalaryMin(), updateRequest.getSalaryMax());

        Job job = new Job();
        BeanUtil.copyProperties(updateRequest, job);
        job.setId(id);

        baseMapper.updateById(job);
        log.info("更新岗位成功: {}", id);
        
        // 重新查询返回完整信息
        Job updatedJob = baseMapper.selectById(id);
        return convertToVO(updatedJob);
    }

    @Override
    public JobVO getJobById(Long id, Integer userType) {
        Job job = baseMapper.selectById(id);
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }

        // 应聘者只能查看已发布的岗位
        if (SystemConstants.UserType.CANDIDATE.equals(userType)) {
            if (!SystemConstants.JobStatus.PUBLISHED.equals(job.getStatus())) {
                throw new BusinessException(ResultCode.JOB_NOT_FOUND);
            }
        }

        return convertToVO(job);
    }

    @Override
    public PageResponse<JobVO> getJobList(JobPageRequest pageRequest, Integer userType) {
        LambdaQueryWrapper<Job> queryWrapper = new LambdaQueryWrapper<>();

        // 应聘者只能查看已发布的岗位
        if (SystemConstants.UserType.CANDIDATE.equals(userType)) {
            queryWrapper.eq(Job::getStatus, SystemConstants.JobStatus.PUBLISHED);
        }

        // 岗位名称搜索
        if (StrUtil.isNotBlank(pageRequest.getJobTitle())) {
            queryWrapper.like(Job::getJobTitle, pageRequest.getJobTitle());
        }

        // 部门名称搜索
        if (StrUtil.isNotBlank(pageRequest.getDepartmentName())) {
            queryWrapper.like(Job::getDepartmentName, pageRequest.getDepartmentName());
        }

        // 工作地点搜索
        if (StrUtil.isNotBlank(pageRequest.getWorkLocation())) {
            queryWrapper.like(Job::getWorkLocation, pageRequest.getWorkLocation());
        }

        // 状态搜索
        if (pageRequest.getStatus() != null) {
            queryWrapper.eq(Job::getStatus, pageRequest.getStatus());
        }

        // 兼容旧的关键词搜索（如果有的话）
        if (StrUtil.isNotBlank(pageRequest.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                .like(Job::getJobTitle, pageRequest.getKeyword())
                .or().like(Job::getDepartmentName, pageRequest.getKeyword())
                .or().like(Job::getWorkLocation, pageRequest.getKeyword())
                .or().like(Job::getJobResponsibilities, pageRequest.getKeyword())
                .or().like(Job::getJobRequirements, pageRequest.getKeyword())
            );
        }

        // 排序
        if (StrUtil.isNotBlank(pageRequest.getOrderBy())) {
            if ("desc".equalsIgnoreCase(pageRequest.getOrderDirection())) {
                queryWrapper.orderByDesc(Job::getId);
            } else {
                queryWrapper.orderByAsc(Job::getId);
            }
        } else {
            queryWrapper.orderByDesc(Job::getCreateTime);
        }

        // 分页查询
        Page<Job> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        IPage<Job> jobPage = baseMapper.selectPage(page, queryWrapper);

        // 转换为VO
        List<JobVO> jobVOList = jobPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResponse.of(
                pageRequest.getPageNum(),
                pageRequest.getPageSize(),
                jobPage.getTotal(),
                jobVOList
        );
    }

    @Override
    public void deleteJob(Long id) {
        // 验证岗位是否存在
        Job job = baseMapper.selectById(id);
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND.getCode(), "岗位不存在");
        }

        if (SystemConstants.JobStatus.CLOSED.equals(job.getStatus())) {
            log.info("岗位已关闭，无需重复归档: {} - {}", id, job.getJobTitle());
            return;
        }

        // 招聘业务历史数据会引用岗位ID，删除操作只关闭/归档岗位，不物理删除记录。
        Job updateJob = new Job();
        updateJob.setId(id);
        updateJob.setStatus(SystemConstants.JobStatus.CLOSED);
        int result = baseMapper.updateById(updateJob);
        if (result <= 0) {
            throw new BusinessException(ResultCode.DATABASE_ERROR.getCode(), "删除失败");
        }

        log.info("关闭归档岗位成功: {} - {}", id, job.getJobTitle());
    }

    @Override
    public JobVO updateJobStatus(Long id, Integer status) {
        // 验证岗位是否存在
        Job existingJob = baseMapper.selectById(id);
        if (existingJob == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND.getCode(), "岗位不存在");
        }

        validateStatus(status);

        // 更新状态
        Job job = new Job();
        job.setId(id);
        job.setStatus(status);

        int result = baseMapper.updateById(job);
        if (result <= 0) {
            throw new BusinessException(ResultCode.DATABASE_ERROR.getCode(), "更新失败");
        }

        log.info("更新岗位状态成功: {} -> {}", id, status);

        // 重新查询返回完整信息
        Job updatedJob = baseMapper.selectById(id);
        return convertToVO(updatedJob);
    }

    @Override
    public List<JobVO> getAllJobs() {
        log.info("获取所有岗位数据");

        // 查询所有岗位（不包括已删除的）
        List<Job> jobs = baseMapper.selectList(null);

        // 转换为VO对象
        List<JobVO> jobVOList = jobs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        log.info("获取到 {} 个岗位", jobVOList.size());
        return jobVOList;
    }

    @Override
    public JobVO convertToVO(Job job) {
        JobVO jobVO = BeanUtil.copyProperties(job, JobVO.class);
        
        // 设置状态描述
        jobVO.setStatusDesc(CommonUtil.getJobStatusDesc(job.getStatus()));
        
        // 设置薪资范围描述
        if (job.getSalaryMin() != null && job.getSalaryMax() != null) {
            jobVO.setSalaryRange(job.getSalaryMin() + "-" + job.getSalaryMax() + "元");
        } else if (job.getSalaryMin() != null) {
            jobVO.setSalaryRange(job.getSalaryMin() + "元起");
        } else if (job.getSalaryMax() != null) {
            jobVO.setSalaryRange("最高" + job.getSalaryMax() + "元");
        } else {
            jobVO.setSalaryRange("面议");
        }
        
        setRecruiterName(job, jobVO);
        
        return jobVO;
    }

    @Override
    public String applyJob(Long jobId, Long userId) {
        // 验证岗位是否存在
        Job job = baseMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND.getCode(), "岗位不存在");
        }

        // 验证岗位状态是否为已发布
        if (!SystemConstants.JobStatus.PUBLISHED.equals(job.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该岗位暂未发布，无法申请");
        }

        ApplicationCreateRequest request = new ApplicationCreateRequest();
        request.setJobId(jobId);

        try {
            Result<ApplicationApplyResponse> result = applicationServiceClient.createApplication(
                    request,
                    userId,
                    SystemConstants.UserType.CANDIDATE);
            if (result == null) {
                throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(), "申请服务无响应");
            }
            if (!result.isSuccess()) {
                throw new BusinessException(result.getCode(), result.getMessage());
            }
            ApplicationApplyResponse application = result.getData();
            log.info("用户申请岗位成功: 用户ID={}, 岗位ID={}, 申请ID={}, 岗位名称={}",
                    userId, jobId, application == null ? null : application.getId(), job.getJobTitle());
            return "申请已提交，请上传简历完善申请材料。";
        } catch (FeignException e) {
            throw mapApplicationFeignException(e);
        }
    }

    private void validateStatus(Integer status) {
        if (status == null
                || (!SystemConstants.JobStatus.DRAFT.equals(status)
                && !SystemConstants.JobStatus.PUBLISHED.equals(status)
                && !SystemConstants.JobStatus.CLOSED.equals(status))) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "无效的状态值");
        }
    }

    private void validateSalaryRange(BigDecimal salaryMin, BigDecimal salaryMax) {
        if (salaryMin != null && salaryMin.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "最低薪资不能小于0");
        }
        if (salaryMax != null && salaryMax.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "最高薪资不能小于0");
        }
        if (salaryMin != null && salaryMax != null && salaryMin.compareTo(salaryMax) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "最低薪资不能高于最高薪资");
        }
    }

    private void setRecruiterName(Job job, JobVO jobVO) {
        if (job.getRecruiterId() == null) {
            return;
        }

        try {
            Result<UserServiceClient.UserInfo> result =
                    userServiceClient.getUserById(job.getRecruiterId(), SystemConstants.UserType.HR);
            if (result.isSuccess() && result.getData() != null) {
                UserServiceClient.UserInfo userInfo = result.getData();
                jobVO.setRecruiterName(StrUtil.blankToDefault(userInfo.getName(), userInfo.getUsername()));
            }
        } catch (Exception e) {
            log.warn("获取岗位负责人信息失败: recruiterId={}", job.getRecruiterId(), e);
        }
    }

    private BusinessException mapApplicationFeignException(FeignException e) {
        String message = extractFeignErrorMessage(e, "提交申请失败");
        if (e.status() == ResultCode.APPLICATION_EXISTS.getCode()) {
            return new BusinessException(ResultCode.APPLICATION_EXISTS.getCode(), message);
        }
        if (e.status() == ResultCode.PARAM_ERROR.getCode()) {
            return new BusinessException(ResultCode.PARAM_ERROR.getCode(), message);
        }
        if (e.status() == ResultCode.FORBIDDEN.getCode()) {
            return new BusinessException(ResultCode.FORBIDDEN.getCode(), message);
        }
        if (e.status() == ResultCode.APPLICATION_NOT_FOUND.getCode()) {
            return new BusinessException(ResultCode.APPLICATION_NOT_FOUND.getCode(), message);
        }
        log.warn("调用申请服务失败: status={}, message={}", e.status(), message, e);
        return new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(), "申请服务暂不可用，请稍后重试");
    }

    private String extractFeignErrorMessage(FeignException e, String defaultMessage) {
        String body = e.contentUTF8();
        if (StrUtil.isBlank(body)) {
            return defaultMessage;
        }
        try {
            JsonNode root = OBJECT_MAPPER.readTree(body);
            JsonNode message = root.get("message");
            if (message != null && StrUtil.isNotBlank(message.asText())) {
                return message.asText();
            }
        } catch (Exception ignored) {
            log.debug("解析申请服务错误响应失败: {}", body);
        }
        return defaultMessage;
    }
}
