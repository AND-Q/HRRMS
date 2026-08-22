package com.hrrms.resume;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 简历服务启动类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@SpringBootApplication(scanBasePackages = {"com.hrrms.resume", "com.hrrms.common"})
@EnableDiscoveryClient
@EnableFeignClients
public class ResumeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeApplication.class, args);
    }
}
