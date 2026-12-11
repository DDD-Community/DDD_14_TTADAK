package com.ttadak.member.presentation;

import com.ttadak.member.presentation.dto.MemberProfileResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Member", description = "회원")
public abstract class MemberControllerDocs {

    @Operation(summary = "내 정보 조회", description = """
        로그인한 회원이 자기 회원 id, 이메일, 로그인 종류, 가입한 시각을 본다.

        - 액세스 토큰이 없거나 만료됐거나 서명이 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 액세스 토큰은 맞는데 그 회원이 없으면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<MemberProfileResponse> findProfile(Long memberId);

}
