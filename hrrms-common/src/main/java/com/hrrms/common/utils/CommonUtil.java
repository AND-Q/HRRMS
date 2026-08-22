package com.hrrms.common.utils;

import cn.hutool.core.util.StrUtil;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;

import java.util.regex.Pattern;

/**
 * 通用工具类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public class CommonUtil {

    /**
     * 验证手机号格式
     *
     * @param phone 手机号
     * @return 是否有效
     */
    public static boolean isValidPhone(String phone) {
        if (StrUtil.isBlank(phone)) {
            return false;
        }
        return Pattern.matches(SystemConstants.RegexPattern.PHONE, phone);
    }

    /**
     * 验证邮箱格式
     *
     * @param email 邮箱
     * @return 是否有效
     */
    public static boolean isValidEmail(String email) {
        if (StrUtil.isBlank(email)) {
            return false;
        }
        return Pattern.matches(SystemConstants.RegexPattern.EMAIL, email);
    }

    /**
     * 验证身份证号格式
     *
     * @param idCard 身份证号
     * @return 是否有效
     */
    public static boolean isValidIdCard(String idCard) {
        if (StrUtil.isBlank(idCard)) {
            return false;
        }
        return Pattern.matches(SystemConstants.RegexPattern.ID_CARD, idCard);
    }

    /**
     * 判断是否为HR用户
     *
     * @param userType 用户类型
     * @return 是否为HR
     */
    public static boolean isHR(Integer userType) {
        return SystemConstants.UserType.HR.equals(userType);
    }

    /**
     * 判断是否为应聘者
     *
     * @param userType 用户类型
     * @return 是否为应聘者
     */
    public static boolean isCandidate(Integer userType) {
        return SystemConstants.UserType.CANDIDATE.equals(userType);
    }

    /**
     * 获取用户类型描述
     *
     * @param userType 用户类型
     * @return 类型描述
     */
    public static String getUserTypeDesc(Integer userType) {
        if (SystemConstants.UserType.HR.equals(userType)) {
            return "HR管理员";
        } else if (SystemConstants.UserType.CANDIDATE.equals(userType)) {
            return "应聘者";
        }
        return "未知";
    }

    /**
     * 获取岗位状态描述
     *
     * @param status 岗位状态
     * @return 状态描述
     */
    public static String getJobStatusDesc(Integer status) {
        switch (status) {
            case 1:
                return "草稿";
            case 2:
                return "已发布";
            case 3:
                return "已关闭";
            default:
                return "未知";
        }
    }

    /**
     * 获取面试状态描述
     *
     * @param status 面试状态
     * @return 状态描述
     */
    public static String getInterviewStatusDesc(Integer status) {
        if (SystemConstants.InterviewStatus.PENDING.equals(status)) {
            return "待面试";
        } else if (SystemConstants.InterviewStatus.COMPLETED.equals(status)) {
            return "已面试";
        }
        return "未知";
    }

    /**
     * 获取面试结果描述
     *
     * @param result 面试结果
     * @return 结果描述
     */
    public static String getInterviewResultDesc(Integer result) {
        if (SystemConstants.InterviewResult.FAILED.equals(result)) {
            return "不通过";
        } else if (SystemConstants.InterviewResult.PASSED.equals(result)) {
            return "通过";
        }
        return "未知";
    }

    /**
     * 获取录用状态描述
     *
     * @param status 录用状态
     * @return 状态描述
     */
    public static String getOfferStatusDesc(Integer status) {
        switch (status) {
            case 0:
                return "待确认";
            case 1:
                return "已接受";
            case 2:
                return "已拒绝";
            default:
                return "未知";
        }
    }

    /**
     * 脱敏手机号
     *
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    public static String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 脱敏邮箱
     *
     * @param email 邮箱
     * @return 脱敏后的邮箱
     */
    public static String maskEmail(String email) {
        if (StrUtil.isBlank(email) || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];
        
        if (username.length() <= 2) {
            return email;
        }
        
        String maskedUsername = username.substring(0, 1) + "***" + username.substring(username.length() - 1);
        return maskedUsername + "@" + domain;
    }

    /**
     * 脱敏身份证号
     *
     * @param idCard 身份证号
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (StrUtil.isBlank(idCard) || idCard.length() != 18) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(14);
    }

    /**
     * 检查文件类型是否允许
     *
     * @param contentType 文件类型
     * @return 是否允许
     */
    public static boolean isAllowedFileType(String contentType) {
        if (StrUtil.isBlank(contentType)) {
            return false;
        }
        for (String allowedType : SystemConstants.FileConstants.ALLOWED_FILE_TYPES) {
            if (allowedType.equals(contentType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查文件大小是否超限
     *
     * @param fileSize 文件大小
     * @return 是否超限
     */
    public static boolean isFileSizeExceeded(long fileSize) {
        return fileSize > SystemConstants.FileConstants.MAX_FILE_SIZE;
    }

    /**
     * 检查应聘者权限
     *
     * @param userType 用户类型
     * @throws RuntimeException 权限不足时抛出异常
     */
    public static void checkCandidatePermission(Integer userType) {
        if (!isCandidate(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "权限不足，仅应聘者可操作");
        }
    }

    /**
     * 检查HR权限
     *
     * @param userType 用户类型
     * @throws RuntimeException 权限不足时抛出异常
     */
    public static void checkHRPermission(Integer userType) {
        if (!isHR(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "权限不足，仅HR可操作");
        }
    }
}
