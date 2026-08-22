package com.hrrms.application.service;

/**
 * 录用服务接口
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface OfferService {
    
    /**
     * 更新录用状态
     * 
     * @param offerId 录用ID
     * @param status 录用状态（1-已接受，2-已拒绝）
     * @param userId 用户ID
     * @param userType 用户类型
     */
    void updateOfferStatus(Long offerId, Integer status, Long userId, Integer userType);
}