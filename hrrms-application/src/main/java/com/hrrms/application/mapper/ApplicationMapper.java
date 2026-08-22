package com.hrrms.application.mapper;

import com.hrrms.application.entity.ApplicationVO;
import com.hrrms.application.entity.JobApplication;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 申请数据访问层
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Mapper
public interface ApplicationMapper {

    /**
     * 新增申请记录
     *
     * @param application 申请记录
     * @return 影响行数
     */
    @Insert({
        "INSERT INTO job_application (candidate_id, job_id, resume_id, status, apply_time, create_time, update_time)",
        "VALUES (#{candidateId}, #{jobId}, #{resumeId}, #{status}, #{applyTime}, #{createTime}, #{updateTime})"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertApplication(JobApplication application);

    /**
     * 查询申请记录
     *
     * @param candidateId 候选人ID
     * @param jobId 岗位ID
     * @return 申请记录
     */
    @Select("SELECT id, candidate_id, job_id, resume_id, status, apply_time, create_time, update_time FROM job_application WHERE candidate_id = #{candidateId} AND job_id = #{jobId} LIMIT 1")
    JobApplication selectByCandidateAndJob(@Param("candidateId") Long candidateId, @Param("jobId") Long jobId);

    /**
     * 查询申请记录
     *
     * @param applicationId 申请ID
     * @return 申请记录
     */
    @Select("SELECT id, candidate_id, job_id, resume_id, status, apply_time, create_time, update_time FROM job_application WHERE id = #{applicationId}")
    JobApplication selectById(@Param("applicationId") Long applicationId);

    /**
     * 查询岗位状态
     *
     * @param jobId 岗位ID
     * @return 岗位状态
     */
    @Select("SELECT status FROM job WHERE id = #{jobId}")
    Integer selectJobStatus(@Param("jobId") Long jobId);

    /**
     * 检查简历是否属于指定候选人和岗位
     *
     * @param resumeId 简历ID
     * @param candidateId 候选人ID
     * @param jobId 岗位ID
     * @return 是否匹配
     */
    @Select({
        "SELECT COUNT(*) > 0 FROM resume",
        "WHERE id = #{resumeId}",
        "AND candidate_id = #{candidateId}",
        "AND job_id = #{jobId}"
    })
    boolean isResumeBelongsToCandidateJob(@Param("resumeId") Long resumeId,
                                          @Param("candidateId") Long candidateId,
                                          @Param("jobId") Long jobId);

    /**
     * 绑定简历
     *
     * @param candidateId 候选人ID
     * @param jobId 岗位ID
     * @param resumeId 简历ID
     * @return 影响行数
     */
    @Update({
        "UPDATE job_application",
        "SET resume_id = #{resumeId}, update_time = NOW()",
        "WHERE candidate_id = #{candidateId}",
        "AND job_id = #{jobId}",
        "AND (resume_id IS NULL OR resume_id = #{resumeId})"
    })
    int bindResume(@Param("candidateId") Long candidateId,
                   @Param("jobId") Long jobId,
                   @Param("resumeId") Long resumeId);
    
    /**
     * 查询候选人申请列表
     *
     * @param candidateId 候选人ID
     * @return 申请列表
     */
    @Select("SELECT * FROM v_application_detail WHERE candidate_id = #{candidateId} ORDER BY update_time DESC")
    List<ApplicationVO> getCandidateApplications(@Param("candidateId") Long candidateId);

    /**
     * 查询申请详情
     *
     * @param applicationId 申请ID
     * @return 申请详情
     */
    @Select("SELECT * FROM v_application_detail WHERE id = CONCAT('A', #{applicationId})")
    ApplicationVO getApplicationDetailById(@Param("applicationId") Long applicationId);

}
