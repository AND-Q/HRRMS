package com.hrrms.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 通用状态码
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    
    // 参数相关 4xx
    PARAM_ERROR(400, "参数错误"),
    PARAM_MISSING(400, "参数缺失"),
    PARAM_INVALID(400, "参数无效"),
    
    // 认证相关 401
    UNAUTHORIZED(401, "未授权"),
    
    // 权限相关 403
    FORBIDDEN(403, "权限不足"),
    ACCESS_DENIED(403, "访问被拒绝"),
    
    // 资源相关 404
    NOT_FOUND(404, "资源不存在"),
    USER_NOT_FOUND(404, "用户不存在"),
    JOB_NOT_FOUND(404, "岗位不存在"),
    RESUME_NOT_FOUND(404, "简历不存在"),
    INTERVIEW_NOT_FOUND(404, "面试记录不存在"),
    OFFER_NOT_FOUND(404, "录用记录不存在"),
    APPLICATION_NOT_FOUND(404, "申请记录不存在"),
    APPLICATION_EXISTS(409, "您已申请过该岗位"),
    INVALID_APPLICATION_STATUS(400, "无效的申请状态"),
    APPLICATION_STATUS_TRANSITION_ERROR(400, "申请状态流转错误"),

    // 业务相关 4xx
    USERNAME_EXISTS(409, "用户名已存在"),
    EMAIL_EXISTS(409, "邮箱已存在"),
    PHONE_EXISTS(409, "手机号已存在"),
    LOGIN_FAILED(401, "登录失败"),
    PASSWORD_ERROR(401, "密码错误"),
    
    // 文件相关
    FILE_UPLOAD_ERROR(500, "文件上传失败"),
    FILE_TYPE_ERROR(400, "文件类型不支持"),
    FILE_SIZE_ERROR(400, "文件大小超出限制"),
    FILE_PARSE_ERROR(500, "文件解析失败"),
    
    // 系统相关 5xx
    SYSTEM_ERROR(500, "系统错误"),
    DATABASE_ERROR(500, "数据库错误"),
    NETWORK_ERROR(500, "网络错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    
    // 业务流程相关
    INTERVIEW_STATUS_ERROR(400, "面试状态错误"),
    OFFER_STATUS_ERROR(400, "录用状态错误"),
    JOB_STATUS_ERROR(400, "岗位状态错误"),
    OPERATION_NOT_ALLOWED(400, "操作不被允许");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态消息
     */
    private final String message;
}
