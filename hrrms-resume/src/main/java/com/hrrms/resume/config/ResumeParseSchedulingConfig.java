package com.hrrms.resume.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 仅在 hrrms.parse.scheduler-enabled=true 时启用定时巡检，便于测试关闭。
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "hrrms.parse.scheduler-enabled", havingValue = "true", matchIfMissing = true)
public class ResumeParseSchedulingConfig {
}