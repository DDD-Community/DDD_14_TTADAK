package com.ttadak.member.presentation.dto;

import com.ttadak.member.domain.Member;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MemberNicknameResponse(
    @Schema(description = "바뀐 닉네임", example = "새따닥이")
    String nickname
) {

    public static MemberNicknameResponse from(Member member) {
        return MemberNicknameResponse.builder()
            .nickname(member.getNickname().value())
            .build();
    }

}
