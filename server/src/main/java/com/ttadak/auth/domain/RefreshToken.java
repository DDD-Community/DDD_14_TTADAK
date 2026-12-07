package com.ttadak.auth.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class RefreshToken extends BaseEntity {

    @Column(nullable = false, unique = true)
    private Long memberId;

    @Column(nullable = false, unique = true)
    private String tokenHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    public static RefreshToken issue(Long memberId, String tokenHash, LocalDateTime expiresAt) {
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.memberId = requireNonNull(memberId, "memberId");
        refreshToken.tokenHash = requireNonNull(tokenHash, "tokenHash");
        refreshToken.expiresAt = requireNonNull(expiresAt, "expiresAt");

        return refreshToken;
    }

    public void reissue(String tokenHash, LocalDateTime expiresAt) {
        this.tokenHash = requireNonNull(tokenHash, "tokenHash");
        this.expiresAt = requireNonNull(expiresAt, "expiresAt");
    }

    public void validateUsable(LocalDateTime now) {
        if (!now.isBefore(expiresAt)) {
            throw new CustomException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
        }
    }

    public void expire(LocalDateTime now) {
        this.expiresAt = requireNonNull(now, "now");
    }

}
