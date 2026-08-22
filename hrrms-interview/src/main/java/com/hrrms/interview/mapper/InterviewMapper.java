package com.hrrms.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrrms.interview.entity.Interview;
import org.apache.ibatis.annotations.Mapper;

/**
 * 面试数据访问层
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Mapper
public interface InterviewMapper extends BaseMapper<Interview> {
    
}
