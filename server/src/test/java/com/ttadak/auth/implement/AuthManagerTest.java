package com.ttadak.auth.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jwt.SignedJWT;
import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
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

    @Covers({"43:AC-1", "R-AUTH-1"})
    @Test
    void 쓸_수_있는_리프레시_토큰을_내면_그_회원의_같은_행이_새_토큰으로_바뀌고_하나만_남는다() {
        IssuedTokens issued = authManager.issueTokens(7L);
        Long savedId = refreshTokenRepository.findAll().getFirst().getId();

        IssuedTokens reissued = authManager.reissueTokens(issued.refreshToken());

        assertThat(refreshTokenRepository.findAll()).singleElement().satisfies(refreshToken -> {
            assertThat(refreshToken.getId()).isEqualTo(savedId);
            assertThat(refreshToken.getTokenHash())
                .isNotEqualTo(sha256(issued.refreshToken()))
                .isEqualTo(sha256(reissued.refreshToken()));
        });
    }

    @Covers("43:AC-1")
    @Test
    void 재발급하면_그_회원의_액세스_토큰을_받는다() throws ParseException {
        authManager.issueTokens(8L);
        IssuedTokens issued = authManager.issueTokens(7L);

        IssuedTokens reissued = authManager.reissueTokens(issued.refreshToken());

        assertThat(SignedJWT.parse(reissued.accessToken()).getJWTClaimsSet().getSubject()).isEqualTo("7");
    }

    @Covers("43:AC-1")
    @Test
    void 재발급하면_리프레시_토큰의_만료_시각이_발급_14일_뒤로_새로_정해진다() {
        IssuedTokens issued = authManager.issueTokens(7L);
        jdbcTemplate.update("update refresh_token set expires_at = ?", LocalDateTime.now().plusMinutes(1));
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        authManager.reissueTokens(issued.refreshToken());

        LocalDateTime after = LocalDateTime.now();
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getExpiresAt)
            .satisfies(expiresAt -> assertThat(expiresAt).isBetween(before.plusDays(14), after.plusDays(14)));
    }

    @Covers("43:AC-1")
    @Test
    void 재발급하면_다른_회원의_리프레시_토큰은_그대로다() {
        IssuedTokens other = authManager.issueTokens(8L);
        IssuedTokens issued = authManager.issueTokens(7L);

        authManager.reissueTokens(issued.refreshToken());

        assertThat(refreshTokenRepository.findByMemberId(8L)).get()
            .extracting(RefreshToken::getTokenHash)
            .isEqualTo(sha256(other.refreshToken()));
    }

    @Covers("43:AC-3")
    @Test
    void 재발급으로_바뀐_이전_리프레시_토큰은_거절되고_저장된_값이_그대로다() {
        IssuedTokens issued = authManager.issueTokens(7L);
        IssuedTokens reissued = authManager.reissueTokens(issued.refreshToken());

        assertThatThrownBy(() -> authManager.reissueTokens(issued.refreshToken()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);

        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getTokenHash)
            .isEqualTo(sha256(reissued.refreshToken()));
    }

    @Covers("43:AC-4")
    @Test
    void 저장돼_있지_않은_값의_리프레시_토큰은_거절되고_저장된_값이_그대로다() {
        IssuedTokens issued = authManager.issueTokens(7L);

        assertThatThrownBy(() -> authManager.reissueTokens("not-saved-refresh-token"))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);

        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getTokenHash)
            .isEqualTo(sha256(issued.refreshToken()));
    }

    @Covers({"43:AC-5", "R-AUTH-2"})
    @Test
    void 만료된_리프레시_토큰은_거절되고_저장된_값이_그대로다() {
        IssuedTokens issued = authManager.issueTokens(7L);
        LocalDateTime expiredAt = LocalDateTime.now().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
        jdbcTemplate.update("update refresh_token set expires_at = ?", expiredAt);

        assertThatThrownBy(() -> authManager.reissueTokens(issued.refreshToken()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);

        assertThat(refreshTokenRepository.findAll()).singleElement().satisfies(refreshToken -> {
            assertThat(refreshToken.getTokenHash()).isEqualTo(sha256(issued.refreshToken()));
            assertThat(refreshToken.getExpiresAt()).isEqualTo(expiredAt);
        });
    }

    @Covers({"43:AC-8", "R-AUTH-3"})
    @Test
    void 회원의_리프레시_토큰을_만료시키면_그_회원의_것만_만료된다() {
        authManager.issueTokens(7L);
        authManager.issueTokens(8L);
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        authManager.expireRefreshToken(7L);

        LocalDateTime after = LocalDateTime.now();
        assertThat(refreshTokenRepository.findByMemberId(7L)).get()
            .extracting(RefreshToken::getExpiresAt)
            .satisfies(expiresAt -> assertThat(expiresAt).isBetween(before, after));
        assertThat(refreshTokenRepository.findByMemberId(8L)).get()
            .extracting(RefreshToken::getExpiresAt)
            .satisfies(expiresAt -> assertThat(expiresAt).isAfter(after.plusDays(13)));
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
