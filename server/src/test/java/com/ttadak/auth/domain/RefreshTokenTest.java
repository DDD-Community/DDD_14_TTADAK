package com.ttadak.auth.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class RefreshTokenTest {

    private static final LocalDateTime EXPIRES_AT = LocalDateTime.of(2026, 12, 20, 10, 0, 0);

    @Covers("R-AUTH-2")
    @Test
    void 만료_시각_직전에는_쓸_수_있다() {
        var refreshToken = RefreshToken.issue(7L, "hash", EXPIRES_AT);

        assertThatCode(() -> refreshToken.validateUsable(EXPIRES_AT.minusSeconds(1)))
            .doesNotThrowAnyException();
    }

    @Covers("R-AUTH-2")
    @Test
    void 만료_시각과_같은_순간에는_쓸_수_없다() {
        var refreshToken = RefreshToken.issue(7L, "hash", EXPIRES_AT);

        assertThatThrownBy(() -> refreshToken.validateUsable(EXPIRES_AT))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
    }

    @Covers("R-AUTH-2")
    @Test
    void 만료_시각이_지난_뒤에는_쓸_수_없다() {
        var refreshToken = RefreshToken.issue(7L, "hash", EXPIRES_AT);

        assertThatThrownBy(() -> refreshToken.validateUsable(EXPIRES_AT.plusSeconds(1)))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
    }

    @Covers("R-AUTH-3")
    @Test
    void 만료시키면_그_순간부터_쓸_수_없다() {
        var refreshToken = RefreshToken.issue(7L, "hash", EXPIRES_AT);
        var now = EXPIRES_AT.minusDays(10);

        refreshToken.expire(now);

        assertThatThrownBy(() -> refreshToken.validateUsable(now))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
    }

}
