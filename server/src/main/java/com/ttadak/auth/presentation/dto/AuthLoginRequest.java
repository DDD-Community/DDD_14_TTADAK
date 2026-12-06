package com.ttadak.auth.presentation.dto;

import com.ttadak.auth.application.dto.LoginSocialAccount;
import com.ttadak.member.domain.SocialProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AuthLoginRequest(
    @Schema(description = "로그인 종류. 지금은 GOOGLE만 받는다", example = "GOOGLE")
    @NotNull(message = "로그인 종류는 필수입니다.")
    SocialProvider provider,

    @Schema(description = "로그인 종류의 라이브러리가 준 ID 토큰", example = "eyJhbGciOiJSUzI1NiIs...")
    @NotBlank(message = "ID 토큰은 필수입니다.")
    String idToken
) {

    public LoginSocialAccount toLoginSocialAccount() {
        return LoginSocialAccount.of(provider, idToken);
    }

}
