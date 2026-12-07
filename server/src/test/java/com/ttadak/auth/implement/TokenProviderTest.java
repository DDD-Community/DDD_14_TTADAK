package com.ttadak.auth.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@IntegrationTest
class TokenProviderTest {

    private final TokenProvider tokenProvider;
    private final JwtDecoder accessTokenDecoder;

    TokenProviderTest(TokenProvider tokenProvider, @Value("${ttadak.auth.jwt.secret}") String secret) {
        this.tokenProvider = tokenProvider;
        this.accessTokenDecoder = NimbusJwtDecoder
            .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
            .build();
    }

    @Covers("41:AC-2")
    @Test
    void 액세스_토큰은_회원의_id를_담고_발급_30분_뒤_만료된다() {
        Instant before = Instant.now().truncatedTo(ChronoUnit.SECONDS);

        String accessToken = tokenProvider.createAccessToken(7L);

        Jwt jwt = accessTokenDecoder.decode(accessToken);
        assertThat(jwt.getSubject()).isEqualTo("7");
        assertThat(jwt.getIssuedAt()).isBetween(before, Instant.now());
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(30));
    }

    @Covers("41:AC-2")
    @Test
    void 리프레시_토큰은_지금부터_14일_뒤_만료된다() {
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        LocalDateTime expiresAt = tokenProvider.refreshTokenExpiresAt();

        assertThat(expiresAt).isBetween(before.plusDays(14), LocalDateTime.now().plusDays(14));
    }

    @Covers("41:AC-3")
    @Test
    void 리프레시_토큰의_해시는_원문과_다르고_같은_원문이면_같다() {
        String refreshToken = tokenProvider.createRefreshToken();

        assertThat(tokenProvider.hashRefreshToken(refreshToken))
            .isNotEqualTo(refreshToken)
            .isEqualTo(tokenProvider.hashRefreshToken(refreshToken))
            .isNotEqualTo(tokenProvider.hashRefreshToken(tokenProvider.createRefreshToken()));
    }

}
