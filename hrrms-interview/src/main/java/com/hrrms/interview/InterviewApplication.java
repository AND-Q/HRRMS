package com.hrrms.interview;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 面试服务启动类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@SpringBootApplication(scanBasePackages = {"com.hrrms.interview", "com.hrrms.common"})
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan("com.hrrms.interview.mapper")
public class InterviewApplication {

    public static void main(String[] args) {
        SpringApplication.run(InterviewApplication.class, args);
    }
}
