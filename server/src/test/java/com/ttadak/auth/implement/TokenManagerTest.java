package com.ttadak.auth.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@IntegrationTest
class TokenManagerTest {

    private final TokenManager tokenManager;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtDecoder accessTokenDecoder;

    TokenManagerTest(
        TokenManager tokenManager,
        RefreshTokenRepository refreshTokenRepository,
        @Value("${ttadak.auth.jwt.secret}") String secret
    ) {
        this.tokenManager = tokenManager;
        this.refreshTokenRepository = refreshTokenRepository;
        this.accessTokenDecoder = NimbusJwtDecoder
            .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
            .build();
    }

    @Covers("41:AC-2")
    @Test
    void 액세스_토큰은_회원의_id를_담고_발급_30분_뒤_만료된다() {
        Instant before = Instant.now().truncatedTo(ChronoUnit.SECONDS);

        IssuedTokens tokens = tokenManager.issue(7L);

        Jwt accessToken = accessTokenDecoder.decode(tokens.accessToken());
        assertThat(accessToken.getSubject()).isEqualTo("7");
        assertThat(accessToken.getIssuedAt()).isBetween(before, Instant.now());
        assertThat(Duration.between(accessToken.getIssuedAt(), accessToken.getExpiresAt()))
            .isEqualTo(Duration.ofMinutes(30));
    }

    @Covers("41:AC-2")
    @Test
    void 리프레시_토큰은_회원과_함께_저장되고_발급_14일_뒤_만료된다() {
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        tokenManager.issue(7L);

        LocalDateTime after = LocalDateTime.now();
        assertThat(refreshTokenRepository.findAll()).singleElement().satisfies(refreshToken -> {
            assertThat(refreshToken.getMemberId()).isEqualTo(7L);
            assertThat(refreshToken.getExpiresAt()).isBetween(before.plusDays(14), after.plusDays(14));
        });
    }

    @Covers("41:AC-3")
    @Test
    void 리프레시_토큰은_원문이_아닌_SHA_256_해시로_저장된다() {
        IssuedTokens tokens = tokenManager.issue(7L);

        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getTokenHash)
            .isNotEqualTo(tokens.refreshToken())
            .isEqualTo(sha256(tokens.refreshToken()));
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

}
