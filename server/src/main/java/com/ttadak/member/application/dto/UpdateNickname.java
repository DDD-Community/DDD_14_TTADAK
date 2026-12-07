package com.ttadak.member.application.dto;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record UpdateNickname(
    String nickname
) {

    public static UpdateNickname from(String nickname) {
        return UpdateNickname.builder()
            .nickname(nickname)
            .build();
    }

}
