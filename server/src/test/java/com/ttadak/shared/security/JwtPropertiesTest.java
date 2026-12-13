package com.ttadak.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class JwtPropertiesTest {

    private static final Duration ACCESS = Duration.ofMinutes(30);
    private static final Duration REFRESH = Duration.ofDays(14);

    @Test
    @Covers("209:AC-3")
    void 비밀_값이_32바이트보다_짧으면_설정_값을_만들_수_없다() {
        String secret = "a".repeat(31);

        assertThatThrownBy(() -> new JwtProperties(secret, ACCESS, REFRESH))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @Covers("209:AC-4")
    void 비밀_값이_32바이트이면_설정_값을_만든다() {
        String secret = "a".repeat(32);

        JwtProperties properties = new JwtProperties(secret, ACCESS, REFRESH);

        assertThat(properties.secret()).isEqualTo(secret);
    }

    @Test
    @Covers("209:AC-3")
    void 글자_수가_32보다_적어도_바이트가_32_이상이면_설정_값을_만든다() {
        // 한글 11자는 33바이트다.
        String secret = "가".repeat(11);

        JwtProperties properties = new JwtProperties(secret, ACCESS, REFRESH);

        assertThat(properties.secret()).isEqualTo(secret);
    }

}
