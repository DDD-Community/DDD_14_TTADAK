package com.ttadak.auth.external;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.oauth2.jwt.Jwt;

class IssuedAtValidatorTest {

    private static final Instant NOW = Instant.parse("2026-12-10T03:00:00Z");

    private final IssuedAtValidator validator = new IssuedAtValidator(
        Clock.fixed(NOW, ZoneOffset.UTC),
        GoogleIdTokenClient.ID_TOKEN_MAX_AGE
    );

    @Covers("138:AC-7")
    @ParameterizedTest
    @ValueSource(strings = {"PT4M59S", "PT5M", "PT0S", "PT-1M"})
    void 발급된_지_5분이_지나지_않은_ID_토큰은_통과한다(String elapsed) {
        Jwt idToken = issuedAt(NOW.minus(Duration.parse(elapsed)));

        boolean hasErrors = validator.validate(idToken).hasErrors();

        assertThat(hasErrors).isFalse();
    }

    @Covers("138:AC-6")
    @ParameterizedTest
    @ValueSource(strings = {"PT5M1S", "PT59M"})
    void 발급된_지_5분이_지난_ID_토큰은_거절된다(String elapsed) {
        Jwt idToken = issuedAt(NOW.minus(Duration.parse(elapsed)));

        boolean hasErrors = validator.validate(idToken).hasErrors();

        assertThat(hasErrors).isTrue();
    }

    private static Jwt issuedAt(Instant issuedAt) {
        return Jwt.withTokenValue("id-token")
            .header("alg", "RS256")
            .subject("google-subject-1")
            .issuedAt(issuedAt)
            .build();
    }

}
