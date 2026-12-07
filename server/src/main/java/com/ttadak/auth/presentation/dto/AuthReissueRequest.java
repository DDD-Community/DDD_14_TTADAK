package com.ttadak.auth.presentation.dto;

import com.ttadak.auth.application.dto.ReissueTokens;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthReissueRequest(
    @Schema(description = "로그인이나 재발급으로 받은 리프레시 토큰", example = "q3J0bF9yZWZyZXNo...")
    @NotBlank(message = "리프레시 토큰은 필수입니다.")
    String refreshToken
) {

    public ReissueTokens toReissueTokens() {
        return ReissueTokens.from(refreshToken);
    }

}
