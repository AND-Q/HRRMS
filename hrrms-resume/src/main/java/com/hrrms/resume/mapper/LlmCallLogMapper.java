package com.hrrms.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrrms.resume.entity.LlmCallLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * LLM 调用日志 Mapper。
 */
@Mapper
public interface LlmCallLogMapper extends BaseMapper<LlmCallLog> {
}