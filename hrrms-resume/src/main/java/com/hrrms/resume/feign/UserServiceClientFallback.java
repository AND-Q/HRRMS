package com.hrrms.resume.feign;

import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import com.hrrms.resume.dto.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 用户服务Feign客户端降级处理
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Component
public class UserServiceClientFallback implements UserServiceClient {

    @Override
    public Result<PageResponse<UserVO>> getCandidateList(Integer pageNum, Integer pageSize, String name, String phone, Integer userType) {
        log.error("调用用户服务获取应聘者列表失败，执行降级处理");
        return Result.error(ResultCode.SERVICE_UNAVAILABLE.getCode(), "用户服务暂时不可用，请稍后重试");
    }

    @Override
    public Result<UserVO> getUserById(Long id, Integer userType) {
        log.error("调用用户服务获取用户信息失败，执行降级处理，用户ID: {}", id);
        return Result.error(ResultCode.SERVICE_UNAVAILABLE.getCode(), "用户服务暂时不可用，请稍后重试");
    }
}
