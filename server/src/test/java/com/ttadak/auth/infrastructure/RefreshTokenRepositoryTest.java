package com.ttadak.auth.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

@RequiredArgsConstructor
@IntegrationTest
class RefreshTokenRepositoryTest {

    private final RefreshTokenRepository refreshTokenRepository;

    @Covers("R-AUTH-1")
    @Test
    void 같은_회원의_리프레시_토큰은_DB가_둘_저장하지_않는다() {
        var expiresAt = LocalDateTime.now().plusDays(14);
        refreshTokenRepository.save(RefreshToken.issue(7L, "hash-1", expiresAt));
        var second = RefreshToken.issue(7L, "hash-2", expiresAt);

        assertThatThrownBy(() -> refreshTokenRepository.save(second))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Covers("268:AC-5")
    @Test
    void 값이_같은_리프레시_토큰은_DB가_둘_저장하지_않는다() {
        var expiresAt = LocalDateTime.now().plusDays(14);
        refreshTokenRepository.save(RefreshToken.issue(7L, "hash-1", expiresAt));
        var sameToken = RefreshToken.issue(8L, "hash-1", expiresAt);

        assertThatThrownBy(() -> refreshTokenRepository.save(sameToken))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

}
