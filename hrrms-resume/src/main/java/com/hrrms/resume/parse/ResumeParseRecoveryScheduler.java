package com.hrrms.resume.parse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每 30 秒巡检：回收租约超时任务、捞取到期 PENDING 任务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "hrrms.parse.scheduler-enabled", havingValue = "true", matchIfMissing = true)
public class ResumeParseRecoveryScheduler {

    private final ResumeParseWorker worker;

    @Scheduled(fixedDelayString = "${hrrms.parse.poll-interval-ms:30000}")
    public void poll() {
        try {
            int recovered = worker.recoverExpiredTasks();
            int submitted = worker.submitDuePendingTasks();
            if (recovered > 0 || submitted > 0) {
                log.info("解析任务巡检完成: recovered={}, submitted={}", recovered, submitted);
            }
        } catch (Exception e) {
            log.error("解析任务巡检失败", e);
        }
    }
}