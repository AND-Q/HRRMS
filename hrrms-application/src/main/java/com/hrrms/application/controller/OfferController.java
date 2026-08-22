package com.hrrms.application.controller;

import com.hrrms.common.result.Result;
import com.hrrms.application.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 录用控制器
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@RestController
@RequestMapping("/applications/offers")
@RequiredArgsConstructor
public class OfferController {
    
    private final OfferService offerService;
    
    /**
     * 更新录用状态
     * 
     * @param id 录用ID
     * @param status 录用状态（1-已接受，2-已拒绝）
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateOfferStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Type", required = false) Integer userType) {
        
        log.info("更新录用状态，录用ID: {}, 状态: {}, 用户ID: {}, 用户类型: {}", id, status, userId, userType);
        
        offerService.updateOfferStatus(id, status, userId, userType);
        return Result.success();
    }
}
