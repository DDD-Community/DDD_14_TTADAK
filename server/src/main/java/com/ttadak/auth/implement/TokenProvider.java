package com.ttadak.auth.implement;

import com.ttadak.shared.security.JwtProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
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

/** 토큰의 값을 만든다. 저장은 하지 않는다. */
@RequiredArgsConstructor
@Component
public class TokenProvider {

    private static final int REFRESH_TOKEN_BYTES = 32;

    private final JwtEncoder accessTokenEncoder;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public String createAccessToken(Long memberId) {
        Instant issuedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(String.valueOf(memberId))
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(jwtProperties.accessTokenValidity()))
            .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return accessTokenEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public String createRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String hashRefreshToken(String refreshToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(refreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public LocalDateTime refreshTokenExpiresAt() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).plus(jwtProperties.refreshTokenValidity());
    }

}
