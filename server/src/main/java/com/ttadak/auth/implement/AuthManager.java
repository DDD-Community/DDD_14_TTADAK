package com.ttadak.auth.implement;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class AuthManager {

    private final TokenProvider tokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;

    /** 회원에게 액세스 토큰과 리프레시 토큰을 준다. 회원의 리프레시 토큰이 있으면 새 토큰으로 바꾸고, 없으면 처음 발급한다. */
    @Transactional
    public IssuedTokens issueTokens(Long memberId) {
        String refreshToken = tokenProvider.createRefreshToken();
        String tokenHash = tokenProvider.hashRefreshToken(refreshToken);
        LocalDateTime expiresAt = tokenProvider.refreshTokenExpiresAt();

        refreshTokenRepository.findByMemberId(memberId)
            .ifPresentOrElse(
                saved -> saved.reissue(tokenHash, expiresAt),
                () -> issueFirstRefreshToken(memberId, tokenHash, expiresAt)
            );

        return new IssuedTokens(tokenProvider.createAccessToken(memberId), refreshToken);
    }

    /** 토큰이 없는 회원의 발급이 거의 같은 때 겹치면 DB의 유일 제약이 막는다. 제약 위반의 메시지에 토큰의 해시가 있어 원인을 붙이지 않는다. */
    private void issueFirstRefreshToken(Long memberId, String tokenHash, LocalDateTime expiresAt) {
        try {
            refreshTokenRepository.saveAndFlush(RefreshToken.issue(memberId, tokenHash, expiresAt));
        } catch (DataIntegrityViolationException ex) {
            throw new CustomException(ErrorCode.DEFAULT_CONFLICT);
        }
    }

}
