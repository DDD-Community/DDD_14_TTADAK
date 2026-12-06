package com.ttadak.auth.presentation;

import com.ttadak.auth.presentation.dto.AuthLoginRequest;
import com.ttadak.auth.presentation.dto.TokenResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Auth", description = "인증")
public abstract class AuthControllerDocs {

    @Operation(summary = "로그인", description = """
        가입한 회원이 Google 계정으로 로그인하고, 액세스 토큰과 리프레시 토큰을 받는다. 인증 없이 부른다.
        로그인하면 그 회원의 이전 리프레시 토큰은 쓸 수 없다.

        - ID 토큰을 확인하지 못하면 AUTH_INVALID_SOCIAL_TOKEN(401)이다.
        - 가입하지 않은 Google 계정이면 MEMBER_NOT_REGISTERED(404)다. 가입 화면으로 보낸다.
        - 같은 회원의 로그인이 거의 같은 때 저장되면 DEFAULT_CONFLICT(409)다.
        - 필수 필드 누락, 로그인 종류가 아닌 값은 DEFAULT_VALIDATION_FAILED(400)다.
        """)
    public abstract ApiResponse<TokenResponse> login(AuthLoginRequest request);

}
