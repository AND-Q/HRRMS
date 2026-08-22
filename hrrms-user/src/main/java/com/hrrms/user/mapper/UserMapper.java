package com.hrrms.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrrms.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问层
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 统计用户是否已被招聘历史引用。
     */
    @Select({
            "SELECT",
            "  (SELECT COUNT(*) FROM job WHERE recruiter_id = #{userId})",
            "+ (SELECT COUNT(*) FROM resume WHERE candidate_id = #{userId})",
            "+ (SELECT COUNT(*) FROM interview WHERE interviewer_id = #{userId})",
            "+ (SELECT COUNT(*) FROM job_application WHERE candidate_id = #{userId})"
    })
    Long countRecruitmentReferences(@Param("userId") Long userId);
}
