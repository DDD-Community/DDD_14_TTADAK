package com.ttadak.shared;

import com.ttadak.auth.implement.SocialAuthClient;
import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;

/** Google 대신 쓰는 fake. {@link #idToken(String)}로 만든 토큰만 확인하고, 이메일은 식별자 뒤에 {@code @gmail.com}을 붙인다. */
public class FakeSocialAuthClient implements SocialAuthClient {

    private static final String PREFIX = "fake-google-id-token.";

    public static String idToken(String subject) {
        return PREFIX + subject;
    }

    public static String emailOf(String subject) {
        return subject + "@gmail.com";
    }

    @Override
    public SocialProvider provider() {
        return SocialProvider.GOOGLE;
    }

    @Override
    public SocialIdentity verify(String token) {
        if (token == null || !token.startsWith(PREFIX)) {
            throw new CustomException(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);
        }
        String subject = token.substring(PREFIX.length());

        return new SocialIdentity(SocialProvider.GOOGLE, subject, emailOf(subject));
    }

}
