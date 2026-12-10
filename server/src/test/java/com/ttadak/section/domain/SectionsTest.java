package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;

class SectionsTest {

    private static final Long MATERIAL_ID = 1L;

    @Covers("93:AC-1")
    @Test
    void 회차_목록의_글자_수는_회차_글자_수의_합이다() {
        Sections sections = new Sections(
            List.of(
                section(1, "가".repeat(1_243)),
                section(2, "가".repeat(1_156))
            )
        );

        assertThat(sections.characterCount()).isEqualTo(2_399);
    }

    @Covers("93:AC-6")
    @Test
    void 회차_목록의_예상_시간은_회차의_예상_시간을_더하지_않고_회차_글자_수의_합으로_계산한다() {
        Sections sections = new Sections(
            List.of(
                section(1, "가".repeat(1_243)),
                section(2, "가".repeat(1_156)),
                section(3, "가".repeat(1_150)),
                section(4, "가".repeat(1_109)),
                section(5, "가".repeat(356)),
                section(6, "가".repeat(1_006))
            )
        );

        assertThat(sections.characterCount()).isEqualTo(6_020);
        assertThat(sections.estimatedMinutes()).isEqualTo(60);
    }

    private static Section section(int sectionOrder, String content) {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("가"), content);
        return Section.confirm(MATERIAL_ID, sectionOrder, draftSection);
    }

}
