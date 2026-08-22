package com.hrrms.resume.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

/**
 * 文件上传配置
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {

    /**
     * 文件上传路径
     */
    private String path = "uploads/resumes/";

    /**
     * 最大文件大小（字节）
     */
    private Long maxSize = 10 * 1024 * 1024L; // 10MB

    /**
     * 允许的文件类型
     */
    private String[] allowedTypes = {
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    };

    /**
     * 允许的文件扩展名
     */
    private String[] allowedExtensions = {
        ".pdf", ".doc", ".docx"
    };
}
