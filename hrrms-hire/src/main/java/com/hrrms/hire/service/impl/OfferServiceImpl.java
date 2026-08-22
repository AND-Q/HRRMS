package com.hrrms.hire.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.hire.dto.OfferCreateRequest;
import com.hrrms.hire.dto.OfferPageRequest;
import com.hrrms.hire.dto.OfferUpdateRequest;
import com.hrrms.hire.entity.Offer;

import com.hrrms.hire.feign.InterviewServiceClient;
import com.hrrms.hire.feign.JobServiceClient;
import com.hrrms.hire.feign.ResumeServiceClient;
import com.hrrms.hire.mapper.OfferMapper;
import com.hrrms.hire.service.OfferService;
import com.hrrms.hire.vo.OfferVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 录用业务逻辑实现类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OfferServiceImpl extends ServiceImpl<OfferMapper, Offer> implements OfferService {

    private final InterviewServiceClient interviewServiceClient;
    private final ResumeServiceClient resumeServiceClient;
    private final JobServiceClient jobServiceClient;


    @Override
    @Transactional
    public Long createOffer(OfferCreateRequest request) {
        // 验证面试已完成且结果通过，防止绕过招聘状态机发放录用
        validateInterviewEligibleForOffer(request.getOfferId());
        
        // 检查是否已经存在录用记录
        LambdaQueryWrapper<Offer> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Offer::getOfferId, request.getOfferId());
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException("该面试记录已存在录用记录");
        }

        Offer offer = new Offer();
        BeanUtil.copyProperties(request, offer);
        offer.setOfferStatus(0); // 默认待确认
        offer.setContractSigned(0); // 默认未签署
        offer.setDocumentsSubmitted(0); // 默认未提交

        this.save(offer);
        log.info("创建录用记录成功，ID: {}", offer.getId());

        // 申请服务已删除，不再关联录用
        log.info("录用创建成功，申请服务已删除: 面试ID={}, 录用ID={}", request.getOfferId(), offer.getId());

        return offer.getId();
    }

    @Override
    @Transactional
    public void updateOffer(OfferUpdateRequest request) {
        Offer offer = this.getById(request.getId());
        if (offer == null) {
            throw new BusinessException("录用记录不存在");
        }

        if (request.getOfferStatus() != null
                || request.getContractSigned() != null
                || request.getDocumentsSubmitted() != null) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED.getCode(),
                    "录用状态、合同签署和材料提交必须通过状态接口更新");
        }
        BeanUtil.copyProperties(request, offer, "id", "offerId", "offerStatus", "contractSigned", "documentsSubmitted");
        this.updateById(offer);
        log.info("更新录用记录成功，ID: {}", offer.getId());
    }

    @Override
    public OfferVO getOfferById(Long id) {
        Offer offer = this.getById(id);
        if (offer == null) {
            throw new BusinessException("录用记录不存在");
        }

        return convertToVO(offer);
    }

    @Override
    public PageResponse<OfferVO> getOfferList(OfferPageRequest pageRequest) {
        LambdaQueryWrapper<Offer> queryWrapper = new LambdaQueryWrapper<>();

        // 身份证号码搜索
        if (StrUtil.isNotBlank(pageRequest.getIdCard())) {
            queryWrapper.like(Offer::getIdCard, pageRequest.getIdCard());
        }

        // 录用状态筛选
        if (pageRequest.getOfferStatus() != null) {
            queryWrapper.eq(Offer::getOfferStatus, pageRequest.getOfferStatus());
        }

        // 合同签署状态筛选
        if (pageRequest.getContractSigned() != null) {
            queryWrapper.eq(Offer::getContractSigned, pageRequest.getContractSigned());
        }

        // 入职材料提交状态筛选
        if (pageRequest.getDocumentsSubmitted() != null) {
            queryWrapper.eq(Offer::getDocumentsSubmitted, pageRequest.getDocumentsSubmitted());
        }

        // 兼容旧的关键词搜索（主要用于身份证号码搜索）
        if (StrUtil.isNotBlank(pageRequest.getKeyword())) {
            queryWrapper.like(Offer::getIdCard, pageRequest.getKeyword());
        }

        // 排序
        if (StrUtil.isNotBlank(pageRequest.getOrderBy())) {
            if ("desc".equalsIgnoreCase(pageRequest.getOrderDirection())) {
                queryWrapper.orderByDesc(Offer::getId);
            } else {
                queryWrapper.orderByAsc(Offer::getId);
            }
        } else {
            queryWrapper.orderByDesc(Offer::getCreateTime);
        }

        // 分页查询
        Page<Offer> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        IPage<Offer> offerPage = baseMapper.selectPage(page, queryWrapper);

        // 转换为VO并填充关联信息
        List<OfferVO> offerVOList = offerPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResponse.of(
                pageRequest.getPageNum(),
                pageRequest.getPageSize(),
                offerPage.getTotal(),
                offerVOList
        );
    }

    @Override
    @Transactional
    public void deleteOffer(Long id) {
        Offer offer = this.getById(id);
        if (offer == null) {
            throw new BusinessException("录用记录不存在");
        }

        throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED.getCode(),
                "录用记录属于招聘历史，禁止物理删除");
    }

    @Override
    public void updateOfferStatus(Long id, Integer status, Long userId, Integer userType) {
        Offer offer = baseMapper.selectById(id);
        if (offer == null) {
            throw new BusinessException("录用记录不存在");
        }

        validateOfferStatusValue(status);

        if (SystemConstants.UserType.CANDIDATE.equals(userType)) {
            if (userId == null || !baseMapper.belongsToCandidate(id, userId)) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权限操作此录用记录");
            }
        } else if (!SystemConstants.UserType.HR.equals(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        validateOfferStatusTransition(offer, status, userType);

        Offer updateOffer = new Offer();
        updateOffer.setId(id);
        updateOffer.setOfferStatus(status);

        baseMapper.updateById(updateOffer);
        log.info("更新录用状态成功: {} -> {}", id, status);
    }

    @Override
    public void updateContractStatus(Long id, Integer status) {
        Offer offer = baseMapper.selectById(id);
        if (offer == null) {
            throw new BusinessException("录用记录不存在");
        }

        validateBinaryStatus(status, "合同签署状态值不正确，必须在0-1范围内");
        validateAcceptedBeforePostOfferStep(offer, "只有候选人接受录用后才能更新合同签署状态");
        validatePostOfferStepTransition(offer.getContractSigned(), status, "合同已签署，不能重置为未签署");

        Offer updateOffer = new Offer();
        updateOffer.setId(id);
        updateOffer.setContractSigned(status);

        baseMapper.updateById(updateOffer);
        log.info("更新合同签署状态成功: {} -> {}", id, status);
    }

    @Override
    public void updateDocumentsStatus(Long id, Integer status) {
        Offer offer = baseMapper.selectById(id);
        if (offer == null) {
            throw new BusinessException("录用记录不存在");
        }

        validateBinaryStatus(status, "入职材料提交状态值不正确，必须在0-1范围内");
        validateAcceptedBeforePostOfferStep(offer, "只有候选人接受录用后才能更新入职材料提交状态");
        validatePostOfferStepTransition(offer.getDocumentsSubmitted(), status, "入职材料已提交，不能重置为未提交");

        Offer updateOffer = new Offer();
        updateOffer.setId(id);
        updateOffer.setDocumentsSubmitted(status);

        baseMapper.updateById(updateOffer);
        log.info("更新入职材料提交状态成功: {} -> {}", id, status);
    }


    private void validateOfferStatusValue(Integer status) {
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException(ResultCode.OFFER_STATUS_ERROR.getCode(), "录用状态值不正确，必须在0-2范围内");
        }
    }

    /**
     * Offer只能由待确认进入接受/拒绝终态，终态不可回退或互转。
     */
    private void validateOfferStatusTransition(Offer offer, Integer targetStatus, Integer userType) {
        Integer currentStatus = offer.getOfferStatus();
        if (currentStatus == null || currentStatus < 0 || currentStatus > 2) {
            throw new BusinessException(ResultCode.OFFER_STATUS_ERROR.getCode(), "当前录用状态异常");
        }
        if (!SystemConstants.OfferStatus.PENDING.equals(currentStatus)
                && !currentStatus.equals(targetStatus)) {
            throw new BusinessException(ResultCode.OFFER_STATUS_ERROR.getCode(), "录用已进入终态，不能再次变更状态");
        }
        if (SystemConstants.OfferStatus.PENDING.equals(currentStatus)
                && SystemConstants.OfferStatus.PENDING.equals(targetStatus)) {
            throw new BusinessException(ResultCode.OFFER_STATUS_ERROR.getCode(), "录用状态已是待确认，无需重复设置");
        }
        if (SystemConstants.UserType.CANDIDATE.equals(userType)
                && SystemConstants.OfferStatus.PENDING.equals(targetStatus)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "应聘者只能接受或拒绝录用");
        }
    }

    private void validateBinaryStatus(Integer status, String message) {
        if (status == null || status < 0 || status > 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), message);
        }
    }

    private void validateAcceptedBeforePostOfferStep(Offer offer, String message) {
        if (!SystemConstants.OfferStatus.ACCEPTED.equals(offer.getOfferStatus())) {
            throw new BusinessException(ResultCode.OFFER_STATUS_ERROR.getCode(), message);
        }
    }

    private void validatePostOfferStepTransition(Integer currentStatus, Integer targetStatus, String completedMessage) {
        if (SystemConstants.ContractStatus.SIGNED.equals(currentStatus)
                && SystemConstants.ContractStatus.NOT_SIGNED.equals(targetStatus)) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED.getCode(), completedMessage);
        }
    }


    /**
     * 验证面试记录可进入录用流程
     */
    private void validateInterviewEligibleForOffer(Long interviewId) {
        try {
            Result<InterviewServiceClient.InterviewInfo> result =
                interviewServiceClient.getInterviewById(interviewId, 0);
            if (!result.isSuccess() || result.getData() == null) {
                throw new BusinessException("面试记录不存在");
            }
            InterviewServiceClient.InterviewInfo interviewInfo = result.getData();
            if (!SystemConstants.InterviewStatus.COMPLETED.equals(interviewInfo.getInterviewStatus())
                    || !SystemConstants.InterviewResult.PASSED.equals(interviewInfo.getInterviewResult())) {
                throw new BusinessException(
                        ResultCode.INTERVIEW_STATUS_ERROR.getCode(),
                        "只有已面试且结果通过的候选人才能发放录用");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("验证面试记录失败: {}", interviewId, e);
            throw new BusinessException("验证面试记录失败");
        }
    }

    /**
     * 转换为VO对象并填充关联信息
     * 实现多层关联查询：面试ID -> 简历ID -> 简历信息 + 岗位ID -> 岗位信息
     */
    @Override
    public OfferVO convertToVO(Offer offer) {
        OfferVO vo = new OfferVO();
        BeanUtil.copyProperties(offer, vo);

        // 设置状态描述
        vo.setOfferStatusDesc(getOfferStatusDesc(offer.getOfferStatus()));
        vo.setContractSignedDesc(getContractSignedDesc(offer.getContractSigned()));
        vo.setDocumentsSubmittedDesc(getDocumentsSubmittedDesc(offer.getDocumentsSubmitted()));

        // 通过面试ID获取面试信息
        try {
            Result<InterviewServiceClient.InterviewInfo> interviewResult =
                interviewServiceClient.getInterviewById(offer.getOfferId(), 0);
            if (interviewResult.isSuccess() && interviewResult.getData() != null) {
                InterviewServiceClient.InterviewInfo interviewInfo = interviewResult.getData();

                // 通过简历ID获取应聘者信息
                if (interviewInfo.getResumeId() != null) {
                    try {
                        Result<ResumeServiceClient.ResumeInfo> resumeResult =
                            resumeServiceClient.getResumeById(interviewInfo.getResumeId(), 0);
                        if (resumeResult.isSuccess() && resumeResult.getData() != null) {
                            ResumeServiceClient.ResumeInfo resumeInfo = resumeResult.getData();
                            vo.setCandidateName(resumeInfo.getCandidateName());
                            vo.setCandidatePhone(resumeInfo.getPhone());
                        }
                    } catch (Exception e) {
                        log.warn("获取简历信息失败: {}", interviewInfo.getResumeId(), e);
                    }
                }

                // 通过岗位ID获取岗位信息
                if (interviewInfo.getPositionId() != null) {
                    try {
                        Result<JobServiceClient.JobInfo> jobResult =
                            jobServiceClient.getJobById(interviewInfo.getPositionId(), 0);
                        if (jobResult.isSuccess() && jobResult.getData() != null) {
                            JobServiceClient.JobInfo jobInfo = jobResult.getData();
                            vo.setJobTitle(jobInfo.getJobTitle());
                            vo.setDepartmentName(jobInfo.getDepartmentName());
                        }
                    } catch (Exception e) {
                        log.warn("获取岗位信息失败: {}", interviewInfo.getPositionId(), e);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("获取面试信息失败: {}", offer.getOfferId(), e);
        }

        return vo;
    }

    /**
     * 获取录用状态描述
     */
    private String getOfferStatusDesc(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待确认";
            case 1: return "已接受";
            case 2: return "已拒绝";
            default: return "未知";
        }
    }

    /**
     * 获取合同签署状态描述
     */
    private String getContractSignedDesc(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "未签署";
            case 1: return "已签署";
            default: return "未知";
        }
    }

    /**
     * 获取入职材料提交状态描述
     */
    private String getDocumentsSubmittedDesc(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "未提交";
            case 1: return "已提交";
            default: return "未知";
        }
    }
}
