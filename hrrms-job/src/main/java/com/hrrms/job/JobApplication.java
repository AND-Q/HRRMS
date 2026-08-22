package com.hrrms.job;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 岗位服务启动类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@SpringBootApplication(scanBasePackages = {"com.hrrms.job", "com.hrrms.common"})
@EnableDiscoveryClient
@EnableFeignClients
public class JobApplication {

    public static void main(String[] args) {
        SpringApplication.run(JobApplication.class, args);
    }
}
