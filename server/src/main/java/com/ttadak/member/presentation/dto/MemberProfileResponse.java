package com.ttadak.member.presentation.dto;

import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MemberProfileResponse(
    @Schema(description = "회원 id", example = "1")
    Long memberId,

    @Schema(description = "닉네임", example = "따닥이")
    String nickname,

    @Schema(description = "이메일. 가입 때 저장한 값 그대로다", example = "ttadak@gmail.com")
    String email,

    @Schema(description = "로그인 종류", example = "GOOGLE")
    SocialProvider provider,

    @Schema(description = "가입한 시각", example = "2026-12-07T10:30:15")
    LocalDateTime createdAt
) {

    public static MemberProfileResponse from(Member member) {
        return MemberProfileResponse.builder()
            .memberId(member.getId())
            .nickname(member.getNickname().value())
            .email(member.getEmail())
            .provider(member.getSocialAccount().provider())
            .createdAt(member.getCreatedAt())
            .build();
    }

}
