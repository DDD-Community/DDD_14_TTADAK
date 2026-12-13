package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;

class SectionSummaryTest {

    @Covers("93:AC-5")
    @Test
    void 회차의_예상_시간은_회차_글자_수로_계산한다() {
        SectionSummary section = new SectionSummary(1L, 1, "선사 시대", List.of("가"), 1_243);

        int estimatedMinutes = section.estimatedMinutes();

        assertThat(estimatedMinutes).isEqualTo(12);
    }

}
