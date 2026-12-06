package com.ttadak.member.application.dto;

import com.ttadak.member.domain.SocialProvider;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record NewSocialAccount(
    SocialProvider provider,
    String idToken
) {

    public static NewSocialAccount of(SocialProvider provider, String idToken) {
        return NewSocialAccount.builder()
            .provider(provider)
            .idToken(idToken)
            .build();
    }

}
