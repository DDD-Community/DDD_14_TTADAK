package com.ttadak.member.presentation;

import com.ttadak.auth.presentation.dto.TokenResponse;
import com.ttadak.member.presentation.dto.MemberNicknameChangeRequest;
import com.ttadak.member.presentation.dto.MemberNicknameResponse;
import com.ttadak.member.presentation.dto.MemberProfileResponse;
import com.ttadak.member.presentation.dto.MemberSignUpRequest;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Member", description = "회원")
public abstract class MemberControllerDocs {

    @Operation(summary = "가입", description = """
        Google 계정으로 처음 들어온 사람이 닉네임과 필수 약관 동의로 가입하고, 액세스 토큰과 리프레시 토큰을 받는다. 인증 없이 부른다.

        - ID 토큰을 확인하지 못하거나 ID 토큰에 이메일이 없으면 AUTH_INVALID_SOCIAL_TOKEN(401)이다.
        - 이미 회원인 Google 계정이면 MEMBER_ALREADY_REGISTERED(409)다.
        - 같은 Google 계정의 가입이 거의 같은 때 저장되면 DEFAULT_CONFLICT(409)다.
        - 닉네임 규칙 위반, 필수 약관 누락, 필수 필드 누락, 로그인 종류나 약관 종류가 아닌 값은 DEFAULT_VALIDATION_FAILED(400)다.
        """)
    public abstract ApiResponse<TokenResponse> signUp(MemberSignUpRequest request);

    @Operation(summary = "내 정보 조회", description = """
        로그인한 회원이 자기 회원 id, 닉네임, 이메일, 로그인 종류, 가입한 시각을 본다.

        - 액세스 토큰이 없거나 만료됐거나 서명이 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 액세스 토큰은 맞는데 그 회원이 없으면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<MemberProfileResponse> findProfile(Long memberId);

    @Operation(summary = "닉네임 변경", description = """
        로그인한 회원이 자기 닉네임을 바꾸고, 바뀐 닉네임을 받는다. 액세스 토큰이 필요하다.

        - 다른 회원이 쓰는 닉네임이나 지금 닉네임과 같은 닉네임도 받는다.
        - 닉네임 규칙 위반, 닉네임 누락은 DEFAULT_VALIDATION_FAILED(400)다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 삭제된 회원(탈퇴한 회원)의 액세스 토큰이면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<MemberNicknameResponse> changeNickname(
        @AuthMember Long memberId,
        MemberNicknameChangeRequest request
    );

}
