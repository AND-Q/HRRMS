package com.hrrms.gateway.dto;

/**
 * 网关请求用户服务校验Token状态的请求体
 */
public class TokenValidationRequest {
    private Long userId;
    private Integer userType;
    private String username;
    private Integer tokenVersion;

    public TokenValidationRequest() {
    }

    public TokenValidationRequest(Long userId, Integer userType, String username, Integer tokenVersion) {
        this.userId = userId;
        this.userType = userType;
        this.username = username;
        this.tokenVersion = tokenVersion;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getTokenVersion() {
        return tokenVersion;
    }

    public void setTokenVersion(Integer tokenVersion) {
        this.tokenVersion = tokenVersion;
    }
}
