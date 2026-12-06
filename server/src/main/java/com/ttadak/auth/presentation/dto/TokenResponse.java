package com.ttadak.auth.presentation.dto;

import com.ttadak.auth.implement.IssuedTokens;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record TokenResponse(
    @Schema(description = "액세스 토큰. 발급 30분 뒤 만료된다", example = "eyJhbGciOiJIUzI1NiJ9...")
    String accessToken,

    @Schema(description = "리프레시 토큰. 발급 14일 뒤 만료된다", example = "q3J0bF9yZWZyZXNo...")
    String refreshToken
) {

    public static TokenResponse from(IssuedTokens tokens) {
        return TokenResponse.builder()
            .accessToken(tokens.accessToken())
            .refreshToken(tokens.refreshToken())
            .build();
    }

}
