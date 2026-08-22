package com.hrrms.common.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Result类测试
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public class ResultTest {

    @Test
    public void testSuccessResult() {
        // 测试成功响应
        Result<String> result = Result.success("test data");
        
        assertTrue(result.isSuccess());
        assertFalse(result.isError());
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertEquals("test data", result.getData());
        assertNotNull(result.getTimestamp());
    }

    @Test
    public void testErrorResult() {
        // 测试失败响应
        Result<Void> result = Result.error("操作失败");
        
        assertFalse(result.isSuccess());
        assertTrue(result.isError());
        assertEquals(500, result.getCode());
        assertEquals("操作失败", result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
    }

    @Test
    public void testResultWithCode() {
        // 测试使用ResultCode的响应
        Result<Void> result = Result.error(ResultCode.UNAUTHORIZED);
        
        assertEquals(401, result.getCode());
        assertEquals("未授权", result.getMessage());
    }
}
