package com.hrrms.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrrms.resume.entity.ResumeParseTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 解析任务 Mapper。
 */
@Mapper
public interface ResumeParseTaskMapper extends BaseMapper<ResumeParseTask> {

    /**
     * 原子抢占任务：只有 PENDING 且到达重试时间的任务才能被抢到。
     */
    @Update("""
            UPDATE resume_parse_task
               SET status = 'PARSING',
                   attempt_count = attempt_count + 1,
                   lease_expire_at = #{leaseExpireAt,jdbcType=TIMESTAMP},
                   next_retry_at = NULL,
                   error_code = NULL,
                   error_message = NULL,
                   update_time = NOW()
             WHERE id = #{taskId}
               AND status = 'PENDING'
               AND (next_retry_at IS NULL OR next_retry_at <= NOW())
            """)
    int claim(@Param("taskId") Long taskId, @Param("leaseExpireAt") LocalDateTime leaseExpireAt);

    /**
     * 完成任务/更新重试状态：以 attempt_count 作为 Fencing Token。
     * 只有仍处于 PARSING 且 attempt 未被回收重抢时才允许写回。
     */
    @Update("""
            UPDATE resume_parse_task
               SET status = #{status},
                   lease_expire_at = NULL,
                   next_retry_at = #{nextRetryAt,jdbcType=TIMESTAMP},
                   error_code = #{errorCode,jdbcType=VARCHAR},
                   error_message = #{errorMessage,jdbcType=VARCHAR},
                   update_time = NOW()
             WHERE id = #{id}
               AND status = 'PARSING'
               AND attempt_count = #{expectedAttempt}
            """)
    int finishIfOwned(@Param("id") Long id,
                      @Param("expectedAttempt") Integer expectedAttempt,
                      @Param("status") String status,
                      @Param("nextRetryAt") LocalDateTime nextRetryAt,
                      @Param("errorCode") String errorCode,
                      @Param("errorMessage") String errorMessage);

    /**
     * 租约回收 CAS：只有任务仍处于 PARSING 且租约确实过期时才允许回收，
     * 防止慢 Worker 刚写入 SUCCEEDED 后被巡检覆盖。
     */
    @Update("""
            UPDATE resume_parse_task
               SET status = #{status},
                   lease_expire_at = NULL,
                   next_retry_at = #{nextRetryAt,jdbcType=TIMESTAMP},
                   error_code = #{errorCode,jdbcType=VARCHAR},
                   error_message = #{errorMessage,jdbcType=VARCHAR},
                   update_time = NOW()
             WHERE id = #{id}
               AND status = 'PARSING'
               AND lease_expire_at < NOW()
            """)
    int recoverExpiredTask(@Param("id") Long id,
                           @Param("status") String status,
                           @Param("nextRetryAt") LocalDateTime nextRetryAt,
                           @Param("errorCode") String errorCode,
                           @Param("errorMessage") String errorMessage);

    @Select("""
            SELECT * FROM resume_parse_task
             WHERE status = 'PARSING'
               AND lease_expire_at IS NOT NULL
               AND lease_expire_at < NOW()
             ORDER BY id
             LIMIT #{limit}
            """)
    List<ResumeParseTask> findExpiredLeases(@Param("limit") int limit);

    @Select("""
            SELECT * FROM resume_parse_task
             WHERE status = 'PENDING'
               AND (next_retry_at IS NULL OR next_retry_at <= NOW())
             ORDER BY id
             LIMIT #{limit}
            """)
    List<ResumeParseTask> findDuePending(@Param("limit") int limit);
}