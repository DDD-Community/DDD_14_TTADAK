package com.ttadak.auth.application.dto;

import com.ttadak.member.domain.SocialProvider;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record LoginSocialAccount(
    SocialProvider provider,
    String idToken
) {

    public static LoginSocialAccount of(SocialProvider provider, String idToken) {
        return LoginSocialAccount.builder()
            .provider(provider)
            .idToken(idToken)
            .build();
    }

}
