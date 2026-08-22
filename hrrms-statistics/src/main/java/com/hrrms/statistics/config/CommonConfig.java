package com.hrrms.statistics.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

/**
 * 公共模块配置
 * 只导入需要的组件
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Configuration
@ComponentScan(
    basePackages = {"com.hrrms.common.result", "com.hrrms.common.exception"},
    excludeFilters = {
        @ComponentScan.Filter(type = FilterType.REGEX,
                             pattern = "com\\.hrrms\\.common\\.(config|util)\\..*")
    }
)
public class CommonConfig {
}
