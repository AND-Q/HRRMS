package com.hrrms.common.config;

import cn.hutool.core.util.StrUtil;
import com.hrrms.common.utils.AuthTokenUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Initializes shared token signing configuration from Spring application config.
 */
@Component
public class AuthTokenConfig {

    public AuthTokenConfig(@Value("${hrrms.auth.secret:}") String secret) {
        if (StrUtil.isNotBlank(secret)) {
            AuthTokenUtil.configureSecret(secret);
        }
    }
}
