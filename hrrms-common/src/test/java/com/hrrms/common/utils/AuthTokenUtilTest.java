package com.hrrms.common.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AuthTokenUtilTest {

    @Test
    void shouldCreateAndValidateConfiguredToken() {
        AuthTokenUtil.configureSecret("test-auth-secret-with-at-least-32-chars");

        String token = AuthTokenUtil.createToken(1L, 2, "alice");
        AuthTokenUtil.TokenClaims claims = AuthTokenUtil.parseAndValidate(token);

        assertNotNull(token);
        assertEquals(1L, claims.getUserId());
        assertEquals(2, claims.getUserType());
        assertEquals("alice", claims.getUsername());
        assertEquals(0, claims.getTokenVersion());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getTokenId());
    }
}
