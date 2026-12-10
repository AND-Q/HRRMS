package com.hrrms.resume.parse;

/**
 * 单次解析上下文。
 */
public record ParseContext(String traceId, Long taskId, Long resumeId) {
}