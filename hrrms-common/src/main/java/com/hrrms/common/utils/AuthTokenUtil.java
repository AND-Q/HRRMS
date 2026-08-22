package com.hrrms.common.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * Small signed-token helper shared by the user service and gateway.
 */
public final class AuthTokenUtil {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long DEFAULT_TTL_SECONDS = 7 * 24 * 60 * 60;
    private static final String SECRET_PROPERTY = "hrrms.auth.secret";
    private static final int MIN_SECRET_LENGTH = 32;
    private static volatile String configuredSecret;

    private AuthTokenUtil() {
    }

    public static void configureSecret(String secret) {
        String normalizedSecret = StrUtil.trim(secret);
        if (StrUtil.isBlank(normalizedSecret) || normalizedSecret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(SECRET_PROPERTY + " 必须配置且长度不少于" + MIN_SECRET_LENGTH + "位");
        }
        configuredSecret = normalizedSecret;
    }

    public static String createToken(Long userId, Integer userType, String username) {
        return createToken(userId, userType, username, 0);
    }

    public static String createToken(Long userId, Integer userType, String username, Integer tokenVersion) {
        long issuedAt = Instant.now().getEpochSecond();
        long expiresAt = issuedAt + DEFAULT_TTL_SECONDS;
        JSONObject payload = new JSONObject();
        payload.put("sub", userId);
        payload.put("typ", userType);
        payload.put("name", username);
        payload.put("ver", tokenVersion == null ? 0 : tokenVersion);
        payload.put("iat", issuedAt);
        payload.put("exp", expiresAt);
        payload.put("jti", UUID.randomUUID().toString());

        String header = base64Url("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String body = base64Url(payload.toJSONString().getBytes(StandardCharsets.UTF_8));
        String signingInput = header + "." + body;
        return signingInput + "." + sign(signingInput);
    }

    public static TokenClaims parseAndValidate(String token) {
        if (StrUtil.isBlank(token)) {
            throw new IllegalArgumentException("Token不能为空");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Token格式无效");
        }

        String signingInput = parts[0] + "." + parts[1];
        String expectedSignature = sign(signingInput);
        if (!MessageDigestUtil.constantTimeEquals(expectedSignature, parts[2])) {
            throw new IllegalArgumentException("Token签名无效");
        }

        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        JSONObject payload = JSON.parseObject(payloadJson);
        Long expiresAt = payload.getLong("exp");
        if (expiresAt == null || expiresAt < Instant.now().getEpochSecond()) {
            throw new IllegalArgumentException("Token已过期");
        }

        TokenClaims claims = new TokenClaims();
        claims.setUserId(payload.getLong("sub"));
        claims.setUserType(payload.getInteger("typ"));
        claims.setUsername(payload.getString("name"));
        claims.setTokenVersion(payload.getInteger("ver"));
        claims.setIssuedAt(payload.getLong("iat"));
        claims.setExpiresAt(expiresAt);
        claims.setTokenId(payload.getString("jti"));
        if (claims.getUserId() == null
                || claims.getUserType() == null
                || claims.getTokenVersion() == null
                || claims.getIssuedAt() == null
                || claims.getTokenId() == null) {
            throw new IllegalArgumentException("Token缺少身份信息");
        }
        if (claims.getIssuedAt() > expiresAt) {
            throw new IllegalArgumentException("Token时间信息无效");
        }
        return claims;
    }

    private static String sign(String signingInput) {
        String secret = resolveSecret();
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return base64Url(mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Token签名失败", e);
        }
    }

    private static String resolveSecret() {
        String secret = configuredSecret;
        if (StrUtil.isBlank(secret) || secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(SECRET_PROPERTY + " 必须配置且长度不少于" + MIN_SECRET_LENGTH + "位");
        }
        return secret;
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Data
    public static class TokenClaims {
        private Long userId;
        private Integer userType;
        private String username;
        private Integer tokenVersion;
        private Long issuedAt;
        private Long expiresAt;
        private String tokenId;
    }

    private static final class MessageDigestUtil {
        private MessageDigestUtil() {
        }

        static boolean constantTimeEquals(String left, String right) {
            if (left == null || right == null) {
                return false;
            }
            byte[] leftBytes = left.getBytes(StandardCharsets.UTF_8);
            byte[] rightBytes = right.getBytes(StandardCharsets.UTF_8);
            return java.security.MessageDigest.isEqual(leftBytes, rightBytes);
        }
    }
}
