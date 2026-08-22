package com.hrrms.gateway.config;

import com.hrrms.common.utils.AuthTokenUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Initializes token signing secret without scanning servlet common components.
 */
@Configuration
public class GatewaySecurityConfig {

    public GatewaySecurityConfig(@Value("${hrrms.auth.secret:}") String authSecret) {
        String normalizedAuthSecret = authSecret == null ? "" : authSecret.trim();

        if (!StringUtils.hasText(normalizedAuthSecret)) {
            throw new IllegalStateException("hrrms.auth.secret 必须配置");
        }

        AuthTokenUtil.configureSecret(normalizedAuthSecret);
    }
}
