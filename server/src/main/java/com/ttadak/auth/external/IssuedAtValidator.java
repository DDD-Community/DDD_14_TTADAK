package com.ttadak.auth.external;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * 발급 시각이 서버의 시계보다 늦은 토큰은 거절하지 않는다.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class IssuedAtValidator implements OAuth2TokenValidator<Jwt> {

    private static final OAuth2Error TOO_OLD = new OAuth2Error(
        OAuth2ErrorCodes.INVALID_TOKEN,
        "발급된 지 오래된 ID 토큰",
        null
    );

    private final Clock clock;
    private final Duration maxAge;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        Instant issuedAt = token.getIssuedAt();
        Instant oldestAccepted = clock.instant().minus(maxAge);

        if (issuedAt == null || issuedAt.isBefore(oldestAccepted)) {
            return OAuth2TokenValidatorResult.failure(TOO_OLD);
        }
        return OAuth2TokenValidatorResult.success();
    }

}
