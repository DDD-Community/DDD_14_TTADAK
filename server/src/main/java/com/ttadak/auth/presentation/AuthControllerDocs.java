package com.ttadak.auth.presentation;

import com.ttadak.auth.presentation.dto.AuthLoginRequest;
import com.ttadak.auth.presentation.dto.AuthReissueRequest;
import com.ttadak.auth.presentation.dto.TokenResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Auth", description = "인증")
public abstract class AuthControllerDocs {

    @Operation(summary = "로그인", description = """
        Google 계정으로 로그인하고, 액세스 토큰과 리프레시 토큰을 받는다. 인증 없이 부른다.
        처음 온 Google 계정이면 그 계정으로 가입한 뒤 토큰을 받는다. 같은 Google 계정의 로그인이 겹쳐도 모두 토큰을 받는다.
        로그인하면 그 회원의 이전 리프레시 토큰은 쓸 수 없다.

        - ID 토큰을 확인하지 못하거나, 발급된 지 5분이 지났거나, 처음 온 Google 계정의 ID 토큰에 이메일이 없으면 AUTH_INVALID_SOCIAL_TOKEN(401)이다.
        - 필수 필드 누락, 로그인 종류가 아닌 값은 DEFAULT_VALIDATION_FAILED(400)다.
        """)
    public abstract ApiResponse<TokenResponse> login(AuthLoginRequest request);

    @Operation(summary = "토큰 재발급", description = """
        쓸 수 있는 리프레시 토큰을 내고, 새 액세스 토큰과 새 리프레시 토큰을 받는다. 인증 없이 부른다.
        낸 리프레시 토큰은 새 리프레시 토큰으로 바뀌어 다시 쓸 수 없다.

        - 저장돼 있지 않거나, 새 토큰으로 바뀌었거나, 로그아웃했거나, 만료된 리프레시 토큰이면 AUTH_INVALID_REFRESH_TOKEN(401)이다. 로그인 화면으로 보낸다.
        - 리프레시 토큰이 없거나 빈 값이면 DEFAULT_VALIDATION_FAILED(400)다.
        """)
    public abstract ApiResponse<TokenResponse> reissueTokens(AuthReissueRequest request);

    @Operation(summary = "로그아웃", description = """
        액세스 토큰으로 알아본 회원의 리프레시 토큰을 만료시킨다. 액세스 토큰이 맞아야 한다. 요청 본문은 없다.
        로그아웃한 회원의 액세스 토큰은 만료될 때까지 쓸 수 있다.

        - 액세스 토큰이 없거나, 만료됐거나, 서명이 맞지 않거나, 토큰이 아닌 값이면 DEFAULT_UNAUTHENTICATED(401)다. 만료된 회원은 재발급을 먼저 받은 뒤 부른다.
        """)
    public abstract ApiResponse<Void> logout(Long memberId);

}
