package com.ttadak.auth.external;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.jwk.source.RateLimitReachedException;
import com.nimbusds.jose.proc.SecurityContext;
import com.ttadak.auth.implement.SocialAuthClient;
import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

/**
 * Google ID 토큰을 Google의 공개 키로 확인한다. 공개 키를 받지 못한 실패는 토큰의 잘못이 아니라서 그대로 던진다.
 */
@ConditionalOnProperty(prefix = "ttadak.auth.google", name = "enabled", matchIfMissing = true)
@EnableConfigurationProperties(GoogleProperties.class)
@Component
class GoogleIdTokenClient implements SocialAuthClient {

    static final Duration ID_TOKEN_MAX_AGE = Duration.ofMinutes(5);

    private final JwtDecoder decoder;

    GoogleIdTokenClient(GoogleProperties properties) throws MalformedURLException {
        // Nimbus의 키 소스는 공개 키를 캐시하고 다시 받는 횟수를 제한한다. 모르는 키의 토큰이 요청마다 Google을 부르지 않게 한다.
        JWKSource<SecurityContext> googleKeys = JWKSourceBuilder.create(URI.create(properties.jwkSetUri()).toURL())
            .build();
        NimbusJwtDecoder nimbusDecoder = NimbusJwtDecoder.withJwkSource(googleKeys).build();
        nimbusDecoder.setJwtValidator(validator(properties.clientId(), properties.issuers()));
        this.decoder = nimbusDecoder;
    }

    @Override
    public SocialProvider provider() {
        return SocialProvider.GOOGLE;
    }

    @Override
    public SocialIdentity verify(String idToken) {
        try {
            Jwt jwt = decoder.decode(idToken);
            return new SocialIdentity(SocialProvider.GOOGLE, jwt.getSubject(), jwt.getClaimAsString("email"));
        } catch (BadJwtException ex) {
            throw new CustomException(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);
        } catch (JwtException ex) {
            // 모르는 키의 토큰이 다시 받는 횟수의 제한에 걸리면, 그 토큰은 확인할 수 없는 토큰이다.
            if (ex.getCause() instanceof RateLimitReachedException) {
                throw new CustomException(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);
            }
            throw ex;
        }
    }

    private static OAuth2TokenValidator<Jwt> validator(String clientId, List<String> issuers) {
        return new DelegatingOAuth2TokenValidator<>(
            new JwtTimestampValidator(),
            new IssuedAtValidator(Clock.systemUTC(), ID_TOKEN_MAX_AGE),
            new JwtClaimValidator<String>(JwtClaimNames.ISS, issuers::contains),
            new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD,
                audience -> audience != null && audience.contains(clientId)
            )
        );
    }

}
