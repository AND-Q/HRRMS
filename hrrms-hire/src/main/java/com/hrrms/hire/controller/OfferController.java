package com.hrrms.hire.controller;

import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.result.Result;
import com.hrrms.common.utils.CommonUtil;
import com.hrrms.hire.dto.OfferCreateRequest;
import com.hrrms.hire.dto.OfferPageRequest;
import com.hrrms.hire.dto.OfferUpdateRequest;
import com.hrrms.hire.entity.Offer;
import com.hrrms.hire.service.OfferService;
import com.hrrms.hire.vo.OfferVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 录用控制器
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;

    /**
     * 创建录用记录
     */
    @PostMapping
    public Result<Long> createOffer(@Validated @RequestBody OfferCreateRequest request,
                                   @RequestHeader("X-User-Type") Integer userType) {
        CommonUtil.checkHRPermission(userType);

        Long offerId = offerService.createOffer(request);
        return Result.success(offerId);
    }

    /**
     * 更新录用记录
     */
    @PutMapping
    public Result<Void> updateOffer(@Validated @RequestBody OfferUpdateRequest request,
                                   @RequestHeader("X-User-Type") Integer userType) {
        CommonUtil.checkHRPermission(userType);

        offerService.updateOffer(request);
        return Result.success();
    }

    /**
     * 根据ID获取录用详情
     */
    @GetMapping("/{id}")
    public Result<OfferVO> getOfferById(@PathVariable Long id,
                                       @RequestHeader("X-User-Type") Integer userType) {
        CommonUtil.checkHRPermission(userType);

        OfferVO offer = offerService.getOfferById(id);
        return Result.success(offer);
    }

    /**
     * 分页查询录用记录
     *
     * @param pageRequest 分页请求
     * @param userType 当前用户类型
     * @return 录用列表
     */
    @GetMapping
    public Result<PageResponse<OfferVO>> getOfferList(
            @Validated OfferPageRequest pageRequest,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);

        log.info("分页查询录用列表: {}", pageRequest);
        PageResponse<OfferVO> pageResponse = offerService.getOfferList(pageRequest);
        return Result.success(pageResponse);
    }

    /**
     * 获取所有录用记录（供统计服务调用）
     *
     * @param userType 当前用户类型
     * @return 录用记录列表
     */
    @GetMapping("/all")
    public Result<List<OfferVO>> getAllOffers(@RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        CommonUtil.checkHRPermission(userType);

        List<Offer> offers = offerService.list();
        List<OfferVO> offerVOList = offers.stream()
                .map(offerService::convertToVO)
                .collect(java.util.stream.Collectors.toList());

        return Result.success(offerVOList);
    }

    /**
     * 删除录用记录
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteOffer(@PathVariable Long id,
                                   @RequestHeader("X-User-Type") Integer userType) {
        CommonUtil.checkHRPermission(userType);

        offerService.deleteOffer(id);
        return Result.success();
    }

    /**
     * 更新录用状态（HR和应聘者共用）
     *
     * @param id 录用记录ID
     * @param status 录用状态：0-待确认，1-已接受，2-已拒绝
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateOfferStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        log.info("更新录用状态: {} -> {}", id, status);
        offerService.updateOfferStatus(id, status, userId, userType);
        return Result.success();
    }

    /**
     * 更新合同签署状态
     *
     * @param id 录用记录ID
     * @param status 合同签署状态：0-未签署，1-已签署
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @PutMapping("/{id}/contract")
    public Result<Void> updateContractStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);

        log.info("更新合同签署状态: {} -> {}", id, status);
        offerService.updateContractStatus(id, status);
        return Result.success();
    }

    /**
     * 更新入职材料提交状态
     *
     * @param id 录用记录ID
     * @param status 入职材料提交状态：0-未提交，1-已提交
     * @param userType 当前用户类型
     * @return 操作结果
     */
    @PutMapping("/{id}/documents")
    public Result<Void> updateDocumentsStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {

        CommonUtil.checkHRPermission(userType);

        log.info("更新入职材料提交状态: {} -> {}", id, status);
        offerService.updateDocumentsStatus(id, status);
        return Result.success();
    }
}
