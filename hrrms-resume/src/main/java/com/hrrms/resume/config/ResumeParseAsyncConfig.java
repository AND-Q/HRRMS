package com.hrrms.resume.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 简历解析专用线程池。
 *
 * <p>队列满时只记录日志，不阻塞 Web 线程；任务仍在 DB 中，由定时巡检兜底。</p>
 */
@Slf4j
@Configuration
public class ResumeParseAsyncConfig {

    @Bean("resumeParseExecutor")
    public ThreadPoolTaskExecutor resumeParseExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("resume-parse-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.setRejectedExecutionHandler((runnable, pool) ->
                log.warn("简历解析线程池已满，任务保留在 DB 中等待定时巡检: {}", runnable));
        executor.initialize();
        return executor;
    }

    @Bean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }
}