package com.hrrms.hire;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 录用服务启动类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@SpringBootApplication(scanBasePackages = {"com.hrrms.hire", "com.hrrms.common"})
@EnableFeignClients
public class HireApplication {

    public static void main(String[] args) {
        SpringApplication.run(HireApplication.class, args);
    }
}
