package com.ttadak.auth.implement;

import com.ttadak.member.domain.SocialProvider;

/** 로그인 종류가 확인한 신원. 이메일이 없는 경우가 있다. */
public record SocialIdentity(
    SocialProvider provider,
    String subject,
    String email
) {

    public boolean hasEmail() {
        return email != null && !email.isBlank();
    }

}
