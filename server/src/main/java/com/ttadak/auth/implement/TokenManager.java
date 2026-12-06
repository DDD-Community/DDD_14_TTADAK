package com.ttadak.auth.implement;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.shared.security.JwtProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class TokenManager {

    private static final int REFRESH_TOKEN_BYTES = 32;

    private final JwtEncoder accessTokenEncoder;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public IssuedTokens issue(Long memberId) {
        // JWT의 시각은 초 단위라, 저장하는 만료 시각과 맞추려고 초 아래를 버린다.
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        String refreshToken = newRefreshToken();

        refreshTokenRepository.save(
            RefreshToken.issue(memberId, hash(refreshToken), now.plus(jwtProperties.refreshTokenValidity()))
        );

        return new IssuedTokens(accessToken(memberId, now), refreshToken);
    }

    private String accessToken(Long memberId, LocalDateTime now) {
        Instant issuedAt = now.atZone(ZoneId.systemDefault()).toInstant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(String.valueOf(memberId))
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(jwtProperties.accessTokenValidity()))
            .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return accessTokenEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String refreshToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(refreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

}
