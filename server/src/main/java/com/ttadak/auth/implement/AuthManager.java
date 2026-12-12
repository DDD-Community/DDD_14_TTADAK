package com.ttadak.auth.implement;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class AuthManager {

    private final TokenProvider tokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * 회원에게 액세스 토큰과 리프레시 토큰을 준다. 회원의 리프레시 토큰이 있으면 새 토큰으로 바꾸고, 없으면 처음 발급한다. PostgreSQL은 제약을 위반한 트랜잭션에서 다음
     * 쿼리를 받지 않아, 첫 발급에 진 요청이 다시 찾는 조회가 저장과 다른 트랜잭션이 되도록 트랜잭션을 열지 않는다.
     */
    public IssuedTokens issueTokens(Long memberId) {
        String refreshToken = tokenProvider.createRefreshToken();
        String tokenHash = tokenProvider.hashRefreshToken(refreshToken);
        LocalDateTime expiresAt = tokenProvider.refreshTokenExpiresAt();

        Optional<RefreshToken> saved = refreshTokenRepository.findByMemberId(memberId);
        if (saved.isPresent()) {
            reissue(saved.get(), tokenHash, expiresAt);
        } else {
            issueFirstRefreshToken(memberId, tokenHash, expiresAt);
        }

        String accessToken = tokenProvider.createAccessToken(memberId);

        return new IssuedTokens(accessToken, refreshToken);
    }

    /** 쓸 수 있는 리프레시 토큰을 낸 회원에게 두 토큰을 다시 준다. 낸 토큰은 새 토큰으로 바뀐다. */
    @Transactional
    public IssuedTokens reissueTokens(String refreshToken) {
        String tokenHash = tokenProvider.hashRefreshToken(refreshToken);
        RefreshToken saved = refreshTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new CustomException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN));
        saved.validateUsable(LocalDateTime.now());

        String newRefreshToken = tokenProvider.createRefreshToken();
        String newTokenHash = tokenProvider.hashRefreshToken(newRefreshToken);
        LocalDateTime expiresAt = tokenProvider.refreshTokenExpiresAt();
        saved.reissue(newTokenHash, expiresAt);

        log.info("[AuthManager] 토큰 재발급 - memberId={}", saved.getMemberId());

        String accessToken = tokenProvider.createAccessToken(saved.getMemberId());

        return new IssuedTokens(accessToken, newRefreshToken);
    }

    /** 회원의 리프레시 토큰을 쓸 수 없게 한다. 리프레시 토큰이 없으면 아무것도 하지 않는다. */
    @Transactional
    public void expireRefreshToken(Long memberId) {
        refreshTokenRepository.findByMemberId(memberId)
            .ifPresent(saved -> saved.expire(LocalDateTime.now()));
    }

    /** 토큰이 없는 회원의 발급이 거의 같은 때 겹치면 DB의 유일 제약이 막고, 진 요청은 먼저 저장된 리프레시 토큰을 새 토큰으로 바꾼다. */
    private void issueFirstRefreshToken(Long memberId, String tokenHash, LocalDateTime expiresAt) {
        try {
            refreshTokenRepository.saveAndFlush(RefreshToken.issue(memberId, tokenHash, expiresAt));
        } catch (DataIntegrityViolationException ex) {
            RefreshToken saved = refreshTokenRepository.findByMemberId(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_CONFLICT));
            reissue(saved, tokenHash, expiresAt);
        }
    }

    private void reissue(RefreshToken saved, String tokenHash, LocalDateTime expiresAt) {
        saved.reissue(tokenHash, expiresAt);
        refreshTokenRepository.save(saved);
    }

}
