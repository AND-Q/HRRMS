package com.hrrms.resume.parse;

/**
 * 解析任务状态常量。
 */
public final class ParseTaskStatus {

    public static final String PENDING = "PENDING";
    public static final String PARSING = "PARSING";
    public static final String SUCCEEDED = "SUCCEEDED";
    public static final String FAILED = "FAILED";
    public static final String DEAD = "DEAD";

    private ParseTaskStatus() {
    }
}