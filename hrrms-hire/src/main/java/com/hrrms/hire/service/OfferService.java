package com.hrrms.hire.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.hire.dto.OfferCreateRequest;
import com.hrrms.hire.dto.OfferPageRequest;
import com.hrrms.hire.dto.OfferUpdateRequest;
import com.hrrms.hire.entity.Offer;
import com.hrrms.hire.vo.OfferVO;

/**
 * 录用业务逻辑层
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface OfferService extends IService<Offer> {

    /**
     * 创建录用记录
     */
    Long createOffer(OfferCreateRequest request);

    /**
     * 更新录用记录
     */
    void updateOffer(OfferUpdateRequest request);

    /**
     * 根据ID获取录用详情
     */
    OfferVO getOfferById(Long id);

    /**
     * 分页查询录用记录
     */
    PageResponse<OfferVO> getOfferList(OfferPageRequest pageRequest);

    /**
     * 删除录用记录
     */
    void deleteOffer(Long id);

    /**
     * 更新录用状态
     */
    void updateOfferStatus(Long id, Integer status, Long userId, Integer userType);

    /**
     * 更新合同签署状态
     */
    void updateContractStatus(Long id, Integer status);

    /**
     * 更新入职材料提交状态
     */
    void updateDocumentsStatus(Long id, Integer status);

    /**
     * 转换为VO对象
     */
    OfferVO convertToVO(Offer offer);
}
