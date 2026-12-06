package com.ttadak.member.presentation;

import com.ttadak.auth.presentation.dto.TokenResponse;
import com.ttadak.member.presentation.dto.MemberSignUpRequest;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Member", description = "회원")
public abstract class MemberControllerDocs {

    @Operation(summary = "가입", description = """
        Google 계정으로 처음 들어온 사람이 닉네임과 필수 약관 동의로 가입하고, 액세스 토큰과 리프레시 토큰을 받는다. 인증 없이 부른다.

        - ID 토큰을 확인하지 못하면 AUTH_INVALID_SOCIAL_TOKEN(401)이다.
        - 이미 회원인 Google 계정이면 MEMBER_ALREADY_REGISTERED(409)다.
        - 다른 회원이 쓰는 닉네임이면 MEMBER_NICKNAME_DUPLICATED(409)다. 대소문자가 다르면 다른 닉네임이다.
        - 같은 Google 계정이나 같은 닉네임의 가입이 거의 같은 때 저장되면 DEFAULT_CONFLICT(409)다.
        - 닉네임 규칙 위반, 필수 약관 누락, 필수 필드 누락, 로그인 종류나 약관 종류가 아닌 값은 DEFAULT_VALIDATION_FAILED(400)다.
        """)
    public abstract ApiResponse<TokenResponse> signUp(MemberSignUpRequest request);

}
