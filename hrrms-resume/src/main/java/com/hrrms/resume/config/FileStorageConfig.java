package com.hrrms.resume.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;

/**
 * 简历文件存储方式配置。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "file.storage")
public class FileStorageConfig {

    public static final String TYPE_R2 = "r2";
    public static final String TYPE_LOCAL = "local";

    /**
     * local 或 r2。
     */
    private String type = TYPE_R2;

    public boolean isR2() {
        return TYPE_R2.equals(getNormalizedType());
    }

    public boolean isLocal() {
        return TYPE_LOCAL.equals(getNormalizedType());
    }

    public String getNormalizedType() {
        if (type == null || type.isBlank()) {
            return TYPE_R2;
        }
        return type.trim().toLowerCase(Locale.ROOT);
    }

    @PostConstruct
    public void validateType() {
        if (!isR2() && !isLocal()) {
            throw new IllegalArgumentException("file.storage.type 只支持 r2 或 local，当前值: " + type);
        }
    }
}
