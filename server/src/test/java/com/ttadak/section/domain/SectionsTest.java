package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;

class SectionsTest {

    @Covers("93:AC-1")
    @Test
    void 회차_목록의_글자_수는_회차_글자_수의_합이다() {
        Sections sections = new Sections(
            List.of(
                section(1, 1_243),
                section(2, 1_156)
            )
        );

        assertThat(sections.characterCount()).isEqualTo(2_399);
    }

    @Covers("93:AC-6")
    @Test
    void 회차_목록의_예상_시간은_회차의_예상_시간을_더하지_않고_회차_글자_수의_합으로_계산한다() {
        Sections sections = new Sections(
            List.of(
                section(1, 1_243),
                section(2, 1_156),
                section(3, 1_150),
                section(4, 1_109),
                section(5, 356),
                section(6, 1_006)
            )
        );

        assertThat(sections.characterCount()).isEqualTo(6_020);
        assertThat(sections.estimatedMinutes()).isEqualTo(60);
    }

    private static SectionSummary section(int sectionOrder, int characterCount) {
        return new SectionSummary((long) sectionOrder, sectionOrder, "선사 시대", List.of("가"), characterCount);
    }

}
