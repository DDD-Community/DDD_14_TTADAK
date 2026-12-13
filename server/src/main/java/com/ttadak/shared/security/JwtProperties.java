package com.ttadak.shared.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ttadak.auth.jwt")
public record JwtProperties(
    String secret,
    Duration accessTokenValidity,
    Duration refreshTokenValidity
) {

    /** HS256 키의 최소 길이 256비트다(RFC 7518 3.2절). */
    private static final int MIN_SECRET_BYTES = 32;

    public JwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT 비밀 값(JWT_SECRET)은 " + MIN_SECRET_BYTES + "바이트 이상이어야 합니다.");
        }
    }

}
