package com.ttadak.auth.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class AuthManagerTest {

    private final AuthManager authManager;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JdbcTemplate jdbcTemplate;

    @Covers("41:AC-2")
    @Test
    void 리프레시_토큰은_회원과_함께_저장되고_발급_14일_뒤_만료된다() {
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        authManager.issueTokens(7L);

        LocalDateTime after = LocalDateTime.now();
        assertThat(refreshTokenRepository.findAll()).singleElement().satisfies(refreshToken -> {
            assertThat(refreshToken.getMemberId()).isEqualTo(7L);
            assertThat(refreshToken.getExpiresAt()).isBetween(before.plusDays(14), after.plusDays(14));
        });
    }

    @Covers("41:AC-3")
    @Test
    void 리프레시_토큰은_원문이_아닌_SHA_256_해시로_저장된다() {
        IssuedTokens tokens = authManager.issueTokens(7L);

        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getTokenHash)
            .isNotEqualTo(tokens.refreshToken())
            .isEqualTo(sha256(tokens.refreshToken()));
    }

    @Covers({"42:AC-1", "R-AUTH-1"})
    @Test
    void 다시_발급하면_그_회원의_같은_행이_새_토큰으로_바뀌고_하나만_남는다() {
        IssuedTokens previous = authManager.issueTokens(7L);
        Long savedId = refreshTokenRepository.findAll().getFirst().getId();

        IssuedTokens renewed = authManager.issueTokens(7L);

        assertThat(refreshTokenRepository.findAll()).singleElement().satisfies(refreshToken -> {
            assertThat(refreshToken.getId()).isEqualTo(savedId);
            assertThat(refreshToken.getTokenHash())
                .isNotEqualTo(sha256(previous.refreshToken()))
                .isEqualTo(sha256(renewed.refreshToken()));
        });
    }

    @Covers({"42:AC-1", "R-AUTH-1"})
    @Test
    void 다시_발급하면_리프레시_토큰의_만료_시각도_새로_정해진다() {
        authManager.issueTokens(7L);
        jdbcTemplate.update("update refresh_token set expires_at = ?", LocalDateTime.now().minusDays(1));
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        authManager.issueTokens(7L);

        LocalDateTime after = LocalDateTime.now();
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getExpiresAt)
            .satisfies(expiresAt -> assertThat(expiresAt).isBetween(before.plusDays(14), after.plusDays(14)));
    }

    @Covers({"42:AC-1", "R-AUTH-1"})
    @Test
    void 다른_회원의_리프레시_토큰은_발급해도_그대로다() {
        authManager.issueTokens(8L);

        authManager.issueTokens(7L);

        assertThat(refreshTokenRepository.findAll())
            .extracting(RefreshToken::getMemberId)
            .containsExactlyInAnyOrder(7L, 8L);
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
