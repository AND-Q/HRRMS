package com.hrrms.resume.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.resume.config.FileUploadConfig;

import com.hrrms.resume.dto.ApplicationInfo;
import com.hrrms.resume.dto.ApplicationResumeBindRequest;
import com.hrrms.resume.dto.JobVO;
import com.hrrms.resume.dto.ResumeData;
import com.hrrms.resume.dto.ResumePageRequest;
import com.hrrms.resume.dto.ResumeParseResult;
import com.hrrms.resume.service.DeepSeekParserService;
import com.hrrms.resume.service.FileParserService;
import com.hrrms.resume.dto.ResumeUpdateRequest;
import com.hrrms.resume.dto.ResumeVO;
import com.hrrms.resume.entity.Resume;
import com.hrrms.resume.mapper.ResumeMapper;

import com.hrrms.resume.feign.ApplicationServiceClient;
import com.hrrms.resume.feign.JobServiceClient;
import com.hrrms.resume.feign.UserServiceClient;
import com.hrrms.resume.dto.UserVO;
import com.hrrms.common.result.Result;

import com.hrrms.resume.service.ResumeService;
import com.hrrms.resume.storage.ResumeFileStorageService;
import com.hrrms.resume.storage.StoredFile;
import com.hrrms.resume.storage.StoredFileResource;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 简历服务实现类
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final FileUploadConfig fileUploadConfig;
    private final DeepSeekParserService deepSeekParserService;
    private final FileParserService fileParserService;
    private final ResumeFileStorageService resumeFileStorageService;
    //feign调用
    private final UserServiceClient userServiceClient;
    private final JobServiceClient jobServiceClient;
    private final ApplicationServiceClient applicationServiceClient;


    @Override
    public ResumeVO updateResume(Long id, ResumeUpdateRequest updateRequest) {
        // 1. 根据ID查询原始简历记录，判断是否存在
        Resume existingResume = baseMapper.selectById(id);

        if (existingResume == null) {
            throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
        }
        // 2. 创建一个新的 Resume 对象用于更新
        Resume resume = new Resume();
        // 将 updateRequest 中的属性复制到 resume 实体中（自动映射字段）
        BeanUtil.copyProperties(updateRequest, resume);
        // 设置 ID，确保更新的是原记录而不是插入新记录
        resume.setId(id);
        // 3. 更新简历记录
        baseMapper.updateById(resume);
        // log.info("更新简历成功: {}", id);
        // 4. 重新查询数据库，获取最新完整数据（含有数据库自动填充的字段）
        Resume updatedResume = baseMapper.selectById(id);
        // 5. 将实体对象转换为视图对象并返回
        return convertToVO(updatedResume);
    }

    @Override
    public ResumeVO getResumeById(Long id) {
        Resume resume = baseMapper.selectById(id);
        if (resume == null) {
            throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
        }
        return convertToVO(resume);
    }

    @Override
    public PageResponse<ResumeVO> getResumeList(ResumePageRequest pageRequest) {
        // 参数校验
        if (pageRequest == null) {
            pageRequest = new ResumePageRequest();
        }

        LambdaQueryWrapper<Resume> queryWrapper = new LambdaQueryWrapper<>();

        // 应聘者姓名搜索
        if (StrUtil.isNotBlank(pageRequest.getCandidateName())) {
            queryWrapper.like(Resume::getCandidateName, pageRequest.getCandidateName());
        }

        // 联系电话搜索
        if (StrUtil.isNotBlank(pageRequest.getPhone())) {
            queryWrapper.like(Resume::getPhone, pageRequest.getPhone());
        }

        // 解析状态筛选
        if (pageRequest.getParseStatus() != null) {
            queryWrapper.eq(Resume::getParseStatus, pageRequest.getParseStatus());
        }

        // 是否已解析筛选
        if (pageRequest.getIsParsed() != null) {
            queryWrapper.eq(Resume::getIsParsed, pageRequest.getIsParsed());
        }

        // 关键词搜索（兼容原有功能）
        final String keyword = pageRequest.getKeyword();
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like(Resume::getCandidateName, keyword)
                    .or().like(Resume::getPhone, keyword)
                    .or().like(Resume::getEducationBackground, keyword)
                    .or().like(Resume::getWorkExperience, keyword)
                    .or().like(Resume::getSkills, keyword)
            );
        }

        // 排序
        if (StrUtil.isNotBlank(pageRequest.getOrderBy())) {
            if ("desc".equalsIgnoreCase(pageRequest.getOrderDirection())) {
                queryWrapper.orderByDesc(Resume::getId);
            } else {
                queryWrapper.orderByAsc(Resume::getId);
            }
        } else {
            queryWrapper.orderByDesc(Resume::getCreateTime);
        }

        // 分页查询
        Page<Resume> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        IPage<Resume> resumePage = baseMapper.selectPage(page, queryWrapper);

        // 转换为VO（使用批量转换优化性能）
        List<ResumeVO> resumeVOList = convertToVOList(resumePage.getRecords());

        return PageResponse.of(
                pageRequest.getPageNum(),
                pageRequest.getPageSize(),
                resumePage.getTotal(),
                resumeVOList
        );
    }

    @Override
    public void deleteResume(Long id) {
        Resume resume = baseMapper.selectById(id);
        if (resume == null) {
            throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
        }

        if (resume.getCandidateId() != null || resume.getJobId() != null) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED.getCode(),
                    "简历已进入投递流程，禁止物理删除");
        }
        Long referenceCount = baseMapper.countRecruitmentReferences(id);
        if (referenceCount != null && referenceCount > 0) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED.getCode(),
                    "简历已被招聘历史引用，禁止物理删除");
        }

        if (StrUtil.isNotBlank(resume.getFilePath())) {
            try {
                resumeFileStorageService.delete(resume.getFilePath());
            } catch (Exception e) {
                log.warn("删除简历文件失败: {}", resume.getFilePath(), e);
            }
        }

        baseMapper.deleteById(id);
        log.info("删除简历成功: {}", id);
    }

    @Override
    public ResumeVO uploadResumeFile(MultipartFile file) {
        // 检查文件
        validateFile(file);

        try {
            String originalFilename = file.getOriginalFilename();
            StoredFile storedFile = resumeFileStorageService.store(file);

            // 创建简历记录
            Resume resume = new Resume();
            resume.setFilePath(storedFile.location());
            resume.setOriginalFilename(originalFilename);
            resume.setFileSize(file.getSize());
            resume.setFileType(file.getContentType());
            resume.setIsParsed(false);
            resume.setParseStatus(0); // 未解析

            baseMapper.insert(resume);
            log.info("上传简历文件成功: {}", originalFilename);

            return convertToVO(resume);

        } catch (IOException e) {
            log.error("上传简历文件失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
    }

    @Override
    public ResumeVO uploadResumeFile(MultipartFile file, Long candidateId, Long jobId) {
        // 检查文件
        validateFile(file);

        // 验证应聘者ID
        if (candidateId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "应聘者ID不能为空");
        }

        validateCandidateUser(candidateId);

        validateJobApplication(candidateId, jobId);

        StoredFile storedFile = null;
        Resume resume = null;
        try {
            String originalFilename = file.getOriginalFilename();
            storedFile = resumeFileStorageService.store(file);

            // 创建简历记录
            resume = new Resume();
            resume.setCandidateId(candidateId);  // 设置应聘者ID
            resume.setJobId(jobId);  // 设置申请的岗位ID
            resume.setFilePath(storedFile.location());
            resume.setOriginalFilename(originalFilename);
            resume.setFileSize(file.getSize());
            resume.setFileType(file.getContentType());
            resume.setIsParsed(false);
            resume.setParseStatus(0); // 未解析

            baseMapper.insert(resume);
            log.info("为应聘者上传简历文件成功: {}, candidateId: {}, jobId: {}", originalFilename, candidateId, jobId);

            bindApplicationResume(candidateId, jobId, resume.getId());

        } catch (IOException e) {
            log.error("上传简历文件失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        } catch (RuntimeException e) {
            cleanupCreatedResume(resume);
            cleanupStoredFile(storedFile);
            throw e;
        }

        return convertToVO(resume);
    }

    private void validateCandidateUser(Long candidateId) {
        Result<UserVO> userResult;
        try {
            userResult = userServiceClient.getUserById(candidateId, SystemConstants.UserType.HR);
        } catch (Exception e) {
            log.warn("验证应聘者失败，candidateId: {}", candidateId, e);
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "应聘者验证失败");
        }

        if (userResult == null || !userResult.isSuccess() || userResult.getData() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "应聘者不存在");
        }
        if (!SystemConstants.UserType.CANDIDATE.equals(userResult.getData().getUserType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "目标用户不是应聘者，无法上传简历");
        }
    }

    private void validateJobApplication(Long candidateId, Long jobId) {
        if (jobId == null) {
            return;
        }
        if (jobId <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "岗位ID无效");
        }

        JobVO jobVO = getJobForApplication(jobId);
        if (!SystemConstants.JobStatus.PUBLISHED.equals(jobVO.getStatus())) {
            if (SystemConstants.JobStatus.CLOSED.equals(jobVO.getStatus())) {
                throw new BusinessException(ResultCode.JOB_STATUS_ERROR.getCode(), "岗位已关闭，无法投递");
            }
            throw new BusinessException(ResultCode.JOB_STATUS_ERROR.getCode(), "岗位未发布，无法投递");
        }

        ApplicationInfo application = getApplicationForUpload(candidateId, jobId);
        if (application.getResumeId() != null) {
            throw new BusinessException(ResultCode.APPLICATION_EXISTS);
        }

        LambdaQueryWrapper<Resume> duplicateQuery = new LambdaQueryWrapper<>();
        duplicateQuery.eq(Resume::getCandidateId, candidateId)
                .eq(Resume::getJobId, jobId);
        Long duplicateCount = baseMapper.selectCount(duplicateQuery);
        if (duplicateCount != null && duplicateCount > 0) {
            throw new BusinessException(ResultCode.APPLICATION_EXISTS);
        }
    }

    private ApplicationInfo getApplicationForUpload(Long candidateId, Long jobId) {
        try {
            Result<ApplicationInfo> result = applicationServiceClient.getByCandidateAndJob(
                    candidateId,
                    jobId,
                    SystemConstants.UserType.HR);
            if (result == null || !result.isSuccess() || result.getData() == null) {
                throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND.getCode(), "请先申请岗位后再上传简历");
            }
            return result.getData();
        } catch (BusinessException e) {
            throw e;
        } catch (FeignException e) {
            if (e.status() == ResultCode.APPLICATION_NOT_FOUND.getCode()) {
                throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND.getCode(), "请先申请岗位后再上传简历");
            }
            throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(),
                    extractFeignErrorMessage(e, "申请服务暂不可用，请稍后重试"));
        } catch (Exception e) {
            log.warn("验证申请记录失败: candidateId={}, jobId={}", candidateId, jobId, e);
            throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(), "申请服务暂不可用，请稍后重试");
        }
    }

    private void bindApplicationResume(Long candidateId, Long jobId, Long resumeId) {
        if (jobId == null) {
            return;
        }

        ApplicationResumeBindRequest request = new ApplicationResumeBindRequest();
        request.setCandidateId(candidateId);
        request.setJobId(jobId);
        request.setResumeId(resumeId);

        try {
            Result<Void> result = applicationServiceClient.bindResume(
                    request,
                    SystemConstants.UserType.HR);
            if (result == null || !result.isSuccess()) {
                String message = result == null ? "申请服务无响应" : result.getMessage();
                throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(), message);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (FeignException e) {
            throw new BusinessException(
                    e.status() == ResultCode.APPLICATION_NOT_FOUND.getCode()
                            ? ResultCode.APPLICATION_NOT_FOUND.getCode()
                            : ResultCode.SERVICE_UNAVAILABLE.getCode(),
                    extractFeignErrorMessage(e, "绑定申请简历失败，请稍后重试"));
        }
    }

    private void cleanupStoredFile(StoredFile storedFile) {
        if (storedFile == null || StrUtil.isBlank(storedFile.location())) {
            return;
        }
        try {
            resumeFileStorageService.delete(storedFile.location());
        } catch (Exception cleanupException) {
            log.warn("上传流程失败后清理简历文件失败: {}", storedFile.location(), cleanupException);
        }
    }

    private void cleanupCreatedResume(Resume resume) {
        if (resume == null || resume.getId() == null) {
            return;
        }
        try {
            baseMapper.deleteById(resume.getId());
        } catch (Exception cleanupException) {
            log.warn("上传流程失败后清理简历记录失败: {}", resume.getId(), cleanupException);
        }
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

    private JobVO getJobForApplication(Long jobId) {
        try {
            Result<JobVO> jobResult = jobServiceClient.getJobById(jobId, SystemConstants.UserType.HR);
            if (jobResult == null || !jobResult.isSuccess() || jobResult.getData() == null) {
                throw new BusinessException(ResultCode.JOB_NOT_FOUND.getCode(), "岗位不存在");
            }
            return jobResult.getData();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("验证投递岗位失败: jobId={}", jobId, e);
            throw new BusinessException(ResultCode.JOB_NOT_FOUND.getCode(), "岗位不存在或暂不可投递");
        }
    }

    @Override
    public ResumeParseResult parseResumeFile(Long id) {
        Resume resume = baseMapper.selectById(id);
        if (resume == null) {
            throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
        }

        if (StrUtil.isBlank(resume.getFilePath())) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        try {
            // 更新解析状态为解析中
            Resume updateResume = new Resume();
            updateResume.setId(id);
            updateResume.setParseStatus(1); // 解析中
            baseMapper.updateById(updateResume);

            String text;
            try (StoredFileResource storedFileResource = resumeFileStorageService.openAsFile(
                    resume.getFilePath(),
                    resume.getOriginalFilename()
            )) {
                text = fileParserService.extractTextFromFile(storedFileResource.getFile());
            }

            if (StrUtil.isBlank(text)) {
                throw new RuntimeException("无法从文件中提取文本内容");
            }

            // 使用AI解析服务
            ResumeData resumeData = deepSeekParserService.parseResumeText(text);

            // 更新简历信息
            Resume updateResumeData = new Resume();
            updateResumeData.setId(id);
            updateResumeData.setCandidateName(resumeData.getApplicantName());
            updateResumeData.setPhone(resumeData.getPhoneNumber());
            updateResumeData.setEducationBackground(resumeData.getEducationBackground());
            updateResumeData.setWorkExperience(resumeData.getWorkExperience());
            updateResumeData.setSkills(resumeData.getSkills());
            updateResumeData.setIsParsed(true);
            updateResumeData.setParseStatus(2); // 解析成功
            baseMapper.updateById(updateResumeData);

            // 构建解析结果
            ResumeParseResult parseResult = new ResumeParseResult();
            parseResult.setSuccess(true);
            parseResult.setErrorMessage(null); // 成功时错误信息为空
            parseResult.setCandidateName(resumeData.getApplicantName());
            parseResult.setPhone(resumeData.getPhoneNumber());
            parseResult.setEducationBackground(resumeData.getEducationBackground());
            parseResult.setWorkExperience(resumeData.getWorkExperience());
            parseResult.setSkills(resumeData.getSkills());

            log.info("解析简历文件成功: {}", id);
            return parseResult;

        } catch (Exception e) {
            // 更新解析状态为失败
            Resume updateResume = new Resume();
            updateResume.setId(id);
            updateResume.setParseStatus(3); // 解析失败
            baseMapper.updateById(updateResume);

            log.error("解析简历文件失败: {}", id, e);
            throw new BusinessException(ResultCode.FILE_PARSE_ERROR);
        }
    }

    @Override
    public byte[] downloadResumeFile(Long id) {
        Resume resume = baseMapper.selectById(id);
        if (resume == null) {
            throw new BusinessException(ResultCode.RESUME_NOT_FOUND);
        }

        if (StrUtil.isBlank(resume.getFilePath())) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        try {
            return resumeFileStorageService.read(resume.getFilePath());
        } catch (IOException e) {
            log.error("下载简历文件失败: {}", id, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
    }

    @Override
    public ResumeVO convertToVO(Resume resume) {
        ResumeVO resumeVO = BeanUtil.copyProperties(resume, ResumeVO.class);

        // 设置文件大小描述
        if (resume.getFileSize() != null) {
            resumeVO.setFileSizeDesc(formatFileSize(resume.getFileSize()));
        }

        // 设置解析状态描述
        if (resume.getParseStatus() != null) {
            resumeVO.setParseStatusDesc(getParseStatusDesc(resume.getParseStatus()));
        }

        return resumeVO;
    }

    /**
     * 批量转换为VO对象（优化性能，避免N+1查询）
     */
    public List<ResumeVO> convertToVOList(List<Resume> resumes) {
        if (resumes == null || resumes.isEmpty()) {
            return List.of();
        }

        // 批量获取用户信息（这里简化处理，实际可以调用批量查询接口）
        // 由于当前用户服务没有批量查询接口，暂时使用单个查询
        // TODO: 后续可以在用户服务中添加批量查询接口优化性能

        return resumes.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 验证上传文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }

        // 检查文件大小
        if (file.getSize() > fileUploadConfig.getMaxSize()) {
            throw new BusinessException(ResultCode.FILE_SIZE_ERROR);
        }

        // 检查文件类型
        String contentType = file.getContentType();
        boolean isAllowedType = false;
        for (String allowedType : fileUploadConfig.getAllowedTypes()) {
            if (allowedType.equals(contentType)) {
                isAllowedType = true;
                break;
            }
        }

        if (!isAllowedType) {
            throw new BusinessException(ResultCode.FILE_TYPE_ERROR);
        }

        // 检查文件扩展名
        String filename = file.getOriginalFilename();
        if (StrUtil.isBlank(filename)) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }

        boolean isAllowedExtension = false;
        for (String allowedExtension : fileUploadConfig.getAllowedExtensions()) {
            if (filename.toLowerCase().endsWith(allowedExtension)) {
                isAllowedExtension = true;
                break;
            }
        }

        if (!isAllowedExtension) {
            throw new BusinessException(ResultCode.FILE_TYPE_ERROR);
        }
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(Long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }
    }

    /**
     * 获取解析状态描述
     */
    private String getParseStatusDesc(Integer status) {
        switch (status) {
            case 0:
                return "未解析";
            case 1:
                return "解析中";
            case 2:
                return "解析成功";
            case 3:
                return "解析失败";
            default:
                return "未知";
        }
    }

    @Override
    public List<ResumeVO> getAllResumes() {
        log.info("获取所有简历数据");

        // 查询所有简历
        List<Resume> resumes = baseMapper.selectList(null);

        // 转换为VO对象（使用批量转换优化性能）
        List<ResumeVO> resumeVOList = convertToVOList(resumes);

        log.info("获取到 {} 个简历", resumeVOList.size());
        return resumeVOList;
    }

    @Override
    public boolean hasResumeByCandidate(Long candidateId) {
        if (candidateId == null) {
            return false;
        }

        LambdaQueryWrapper<Resume> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Resume::getCandidateId, candidateId);

        Long count = baseMapper.selectCount(queryWrapper);
        return count != null && count > 0;
    }
}
