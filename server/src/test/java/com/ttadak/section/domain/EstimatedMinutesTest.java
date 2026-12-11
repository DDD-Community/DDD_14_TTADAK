package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EstimatedMinutesTest {

    @Covers("85:AC-5")
    @ParameterizedTest(name = "{0}자 → {1}분")
    @CsvSource({"49, 1", "100, 1", "150, 2", "356, 4", "1243, 12"})
    void 예상_시간이_60분보다_작으면_1분_단위로_반올림하고_1분보다_작으면_1분이다(int characterCount, int expectedMinutes) {
        int minutes = EstimatedMinutes.of(characterCount);

        assertThat(minutes).isEqualTo(expectedMinutes);
    }

    @Covers("85:AC-5")
    @ParameterizedTest(name = "{0}자 → {1}분")
    @CsvSource({"5949, 59", "5950, 60", "6000, 60", "6449, 60", "6500, 70"})
    void 예상_시간이_60분_이상이면_10분_단위로_반올림한다(int characterCount, int expectedMinutes) {
        int minutes = EstimatedMinutes.of(characterCount);

        assertThat(minutes).isEqualTo(expectedMinutes);
    }

    @Covers("85:AC-5")
    @ParameterizedTest(name = "{0}자 → {1}분")
    @CsvSource({"59949, 600", "60000, 600", "62999, 600", "63000, 660"})
    void 예상_시간이_600분_이상이면_60분_단위로_반올림한다(int characterCount, int expectedMinutes) {
        int minutes = EstimatedMinutes.of(characterCount);

        assertThat(minutes).isEqualTo(expectedMinutes);
    }

}
