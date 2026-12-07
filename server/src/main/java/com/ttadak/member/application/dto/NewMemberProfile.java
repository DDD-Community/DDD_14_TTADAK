package com.ttadak.member.application.dto;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record NewMemberProfile(
    String nickname
) {

    public static NewMemberProfile from(String nickname) {
        return NewMemberProfile.builder()
            .nickname(nickname)
            .build();
    }

}
