package com.hrrms.resume.parse;

/**
 * 解析错误码。
 */
public final class ParseErrorCode {

    public static final String FILE_NOT_FOUND = "FILE_NOT_FOUND";
    public static final String SCANNED_PDF_UNSUPPORTED = "SCANNED_PDF_UNSUPPORTED";
    public static final String FILE_READ_ERROR = "FILE_READ_ERROR";
    public static final String SCHEMA_INVALID = "SCHEMA_INVALID";
    public static final String JSON_INVALID = "JSON_INVALID";
    public static final String LLM_TIMEOUT = "LLM_TIMEOUT";
    public static final String LLM_ERROR = "LLM_ERROR";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";
    public static final String RESUME_NOT_FOUND = "RESUME_NOT_FOUND";

    private ParseErrorCode() {
    }
}