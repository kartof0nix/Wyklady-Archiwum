package com.pdk.session;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private static final String SECRET = Base64.getEncoder().encodeToString("01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8));

    @BeforeEach
    void setup() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "expiration", 60_000L);
    }

    @Test
    @DisplayName("Generate token and extract username")
    void testGenerateTokenAndExtractUsername() {
        String token = jwtService.generateToken("test-user",5L);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("test-user", jwtService.extractUsername(token));
        assertTrue(jwtService.validateToken(token, "test-user"));
    }

    @Test
    @DisplayName("Validate token fails for a different username")
    void testValidateTokenWithDifferentUsername() {
        String token = jwtService.generateToken("test-user",5L);

        assertFalse(jwtService.validateToken(token, "other-user"));
    }

    @Test
    @DisplayName("Expired token throws ExpiredJwtException")
    void testExpiredTokenValidation() {
        ReflectionTestUtils.setField(jwtService, "expiration", -1_000L);
        String token = jwtService.generateToken("expired-user",5L);

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(token));
        assertThrows(ExpiredJwtException.class, () -> jwtService.validateToken(token, "expired-user"));
    }

    @Test
    @DisplayName("Extract custom claim values from token")
    void testExtractClaim() {
        String token = jwtService.generateToken("claim-user", 5L);
        Date issuedAt = jwtService.extractClaim(token, Claims::getIssuedAt);
        Date expiration = jwtService.extractExpiration(token);
        assertEquals(5L, jwtService.extractUserId(token));

        assertNotNull(issuedAt);
        assertNotNull(expiration);
        assertTrue(expiration.after(issuedAt));
    }
}
