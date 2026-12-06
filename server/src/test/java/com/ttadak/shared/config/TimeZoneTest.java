package com.ttadak.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

@IntegrationTest
class TimeZoneTest {

    @Test
    void 실행_환경의_시간대가_달라도_서버의_현재_시각은_한국_시간이다() {
        ZoneId seoul = ZoneId.of("Asia/Seoul");
        LocalDateTime before = LocalDateTime.now(seoul);

        LocalDateTime now = LocalDateTime.now();

        assertThat(now).isBetween(before, LocalDateTime.now(seoul));
    }

}
