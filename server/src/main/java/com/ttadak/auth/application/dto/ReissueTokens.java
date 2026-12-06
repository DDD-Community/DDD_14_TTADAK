package com.ttadak.auth.application.dto;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record ReissueTokens(
    String refreshToken
) {

    public static ReissueTokens from(String refreshToken) {
        return ReissueTokens.builder()
            .refreshToken(refreshToken)
            .build();
    }

}
