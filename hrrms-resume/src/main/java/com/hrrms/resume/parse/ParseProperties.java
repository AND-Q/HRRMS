package com.hrrms.resume.parse;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 简历解析配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "hrrms.parse")
public class ParseProperties {

    private String promptVersion = "resume-parse-v2";
    private int maxInputChars = 16000;
    private int maxRepairAttempts = 2;
    private int leaseSeconds = 120;
    private boolean schedulerEnabled = true;
    private long pollIntervalMs = 30000L;
    private String model = "deepseek-chat";
}