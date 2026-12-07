package com.ttadak.auth.implement;

import com.ttadak.member.domain.SocialProvider;

/** 소셜 로그인의 신원 확인. 로그인 종류마다 구현이 하나다. */
public interface SocialAuthClient {

    SocialProvider provider();

    /** 확인하지 못하면 {@code AUTH_INVALID_SOCIAL_TOKEN}을 던진다. */
    SocialIdentity verify(String token);

}
