package com.hrrms.application.service.impl;

import com.hrrms.application.feign.HireOfferClient;
import com.hrrms.application.service.OfferService;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 录用服务实现类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OfferServiceImpl implements OfferService {
    
    private final HireOfferClient hireOfferClient;
    
    @Override
    public void updateOfferStatus(Long offerId, Integer status, Long userId, Integer userType) {
        log.info("更新录用状态，录用ID: {}, 状态: {}, 用户ID: {}, 用户类型: {}", offerId, status, userId, userType);
        
        // 验证状态值
        if (status == null || (status != 1 && status != 2)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "录用状态值无效，只能是1（已接受）或2（已拒绝）");
        }

        if (!SystemConstants.UserType.CANDIDATE.equals(userType)
                && !SystemConstants.UserType.HR.equals(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        Result<Void> result;
        try {
            result = hireOfferClient.updateOfferStatus(offerId, status, userId, userType);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用录用服务更新状态失败，录用ID: {}, 状态: {}", offerId, status, e);
            throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(), "录用服务暂不可用");
        }

        if (result == null || result.isError()) {
            Integer code = result == null ? ResultCode.ERROR.getCode() : result.getCode();
            String message = result == null ? "更新录用状态失败" : result.getMessage();
            throw new BusinessException(code, message);
        }
        
        log.info("录用状态更新成功，录用ID: {}, 新状态: {}", offerId, status);
    }
}
