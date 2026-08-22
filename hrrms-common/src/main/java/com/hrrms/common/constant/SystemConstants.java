package com.hrrms.common.constant;

/**
 * 系统常量类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public class SystemConstants {

    /**
     * 用户类型常量
     */
    public static class UserType {
        /** HR管理员 */
        public static final Integer HR = 0;
        /** 应聘者 */
        public static final Integer CANDIDATE = 1;
    }

    /**
     * 岗位状态常量
     */
    public static class JobStatus {
        /** 草稿 */
        public static final Integer DRAFT = 1;
        /** 已发布 */
        public static final Integer PUBLISHED = 2;
        /** 已关闭 */
        public static final Integer CLOSED = 3;
    }

    /**
     * 面试状态常量
     */
    public static class InterviewStatus {
        /** 待面试 */
        public static final Integer PENDING = 0;
        /** 已面试 */
        public static final Integer COMPLETED = 1;
    }

    /**
     * 面试结果常量
     */
    public static class InterviewResult {
        /** 不通过 */
        public static final Integer FAILED = 0;
        /** 通过 */
        public static final Integer PASSED = 1;
    }

    /**
     * 录用状态常量
     */
    public static class OfferStatus {
        /** 待确认 */
        public static final Integer PENDING = 0;
        /** 已接受 */
        public static final Integer ACCEPTED = 1;
        /** 已拒绝 */
        public static final Integer REJECTED = 2;
    }

    /**
     * 合同签署状态常量
     */
    public static class ContractStatus {
        /** 未签署 */
        public static final Integer NOT_SIGNED = 0;
        /** 已签署 */
        public static final Integer SIGNED = 1;
    }

    /**
     * 入职材料提交状态常量
     */
    public static class DocumentStatus {
        /** 未提交 */
        public static final Integer NOT_SUBMITTED = 0;
        /** 已提交 */
        public static final Integer SUBMITTED = 1;
    }

    /**
     * 删除状态常量
     */
    public static class DeleteStatus {
        /** 未删除 */
        public static final Integer NOT_DELETED = 0;
        /** 已删除 */
        public static final Integer DELETED = 1;
    }

    /**
     * 申请状态常量
     */
    public static class ApplicationStatus {
        /** 已申请 */
        public static final String APPLIED = "applied";
        /** 待上传简历 */
        public static final String PENDING_RESUME = "pending_resume";
        /** 待面试 */
        public static final String INTERVIEW_PENDING = "interview_pending";
        /** 已面试 */
        public static final String INTERVIEWED = "interviewed";
        /** 已录用 */
        public static final String HIRED = "hired";
        /** 未录用 */
        public static final String REJECTED = "rejected";
        /** 已接受 */
        public static final String ACCEPTED = "accepted";
        /** 已拒绝 */
        public static final String DECLINED = "declined";
    }

    /**
     * 文件相关常量
     */
    public static class FileConstants {
        /** 允许上传的文件类型 */
        public static final String[] ALLOWED_FILE_TYPES = {
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        };
        
        /** 文件大小限制（10MB） */
        public static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
        
        /** 文件上传路径 */
        public static final String UPLOAD_PATH = "/uploads/resumes/";
    }

    /**
     * 分页常量
     */
    public static class PageConstants {
        /** 默认页码 */
        public static final Integer DEFAULT_PAGE_NUM = 1;
        /** 默认页大小 */
        public static final Integer DEFAULT_PAGE_SIZE = 10;
        /** 最大页大小 */
        public static final Integer MAX_PAGE_SIZE = 100;
    }

    /**
     * 时间格式常量
     */
    public static class DateFormat {
        /** 日期时间格式 */
        public static final String DATETIME = "yyyy-MM-dd HH:mm:ss";
        /** 日期格式 */
        public static final String DATE = "yyyy-MM-dd";
        /** 时间格式 */
        public static final String TIME = "HH:mm:ss";
    }

    /**
     * HTTP请求头常量
     */
    public static class Headers {
        /** 用户ID头 */
        public static final String USER_ID = "X-User-Id";
        /** 用户类型头 */
        public static final String USER_TYPE = "X-User-Type";
    }

    /**
     * 正则表达式常量
     */
    public static class RegexPattern {
        /** 手机号正则 */
        public static final String PHONE = "^1[3-9]\\d{9}$";
        /** 邮箱正则 */
        public static final String EMAIL = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        /** 身份证号正则 */
        public static final String ID_CARD = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";
    }

    /**
     * 缓存过期时间常量（秒）
     */
    public static class CacheExpire {
        /** 用户信息过期时间（30分钟） */
        public static final long USER_INFO = 30 * 60;
        /** 岗位信息过期时间（10分钟） */
        public static final long JOB_INFO = 10 * 60;
        /** 统计数据过期时间（5分钟） */
        public static final long STATISTICS = 5 * 60;
    }
}
