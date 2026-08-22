package com.hrrms.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrrms.resume.entity.Resume;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 简历数据访问层
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {

    /**
     * 统计简历是否已被申请、面试等招聘历史引用。
     */
    @Select({
            "SELECT",
            "  (SELECT COUNT(*) FROM job_application WHERE resume_id = #{resumeId})",
            "+ (SELECT COUNT(*) FROM interview WHERE resume_id = #{resumeId})"
    })
    Long countRecruitmentReferences(@Param("resumeId") Long resumeId);
}
