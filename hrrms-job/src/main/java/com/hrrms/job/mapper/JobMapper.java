package com.hrrms.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrrms.job.entity.Job;
import org.apache.ibatis.annotations.Mapper;

/**
 * 岗位数据访问层
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Mapper
public interface JobMapper extends BaseMapper<Job> {
    
}
