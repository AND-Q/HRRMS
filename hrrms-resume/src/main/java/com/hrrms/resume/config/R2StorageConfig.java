package com.hrrms.resume.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Cloudflare R2 配置。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "file.r2")
public class R2StorageConfig {

    private String accountId;

    private String accessKeyId;

    private String secretAccessKey;

    private String bucket = "hrrms";

    private String prefix = "resumes/";

    private String endpoint;

    public String getEndpoint() {
        if (endpoint != null && !endpoint.isBlank()) {
            return endpoint;
        }
        return "https://" + accountId + ".r2.cloudflarestorage.com";
    }
}
