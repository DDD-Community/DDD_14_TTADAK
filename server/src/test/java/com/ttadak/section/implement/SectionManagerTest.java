package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionText;
import com.ttadak.section.domain.SectionsConfirmedEvent;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

@RequiredArgsConstructor
@IntegrationTest
@RecordApplicationEvents
class SectionManagerTest {

    private static final Long MATERIAL_ID = 1L;

    private final SectionManager sectionManager;
    private final SectionRepository sectionRepository;

    @Covers({"86:AC-1", "R-SECTION-1"})
    @Test
    void 조정한_초안을_확정하면_회차가_보낸_순서대로_저장되고_글은_항목_하나다() {
        String firstContent = "구석기 시대 " + "가".repeat(600);
        String secondContent = "신석기 시대 " + "나".repeat(700);
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기", "시대"), firstContent),
            new AdjustedSection("신석기", List.of("신석기"), secondContent)
        );

        sectionManager.confirm(MATERIAL_ID, adjustedSections);

        assertThat(sectionRepository.findAll(Sort.by("sectionOrder")))
            .extracting(
                Section::getMaterialId,
                Section::getSectionOrder,
                Section::getTitle,
                Section::getKeywords,
                Section::getContent,
                Section::getCharacterCount
            )
            .containsExactly(
                tuple(MATERIAL_ID, 1, "구석기", List.of("구석기", "시대"), List.of(new SectionText(firstContent)), 607),
                tuple(MATERIAL_ID, 2, "신석기", List.of("신석기"), List.of(new SectionText(secondContent)), 707)
            );
    }

    @Covers("86:AC-2")
    @Test
    void 제목과_키워드의_앞뒤에_공백이_있는_회차를_확정하면_공백을_지운_값으로_저장하고_글은_받은_그대로_저장한다() {
        String content = "  구석기 시대에는 뗀석기를 썼다.\n";
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("  구석기 시대 ", List.of(" 뗀석기", "구석기  "), content)
        );

        sectionManager.confirm(MATERIAL_ID, adjustedSections);

        assertThat(sectionRepository.findAll()).singleElement().satisfies(section -> {
            assertThat(section.getTitle()).isEqualTo("구석기 시대");
            assertThat(section.getKeywords()).containsExactly("뗀석기", "구석기");
            assertThat(section.getContent()).containsExactly(new SectionText(content));
        });
    }

    @Covers("86:AC-13")
    @Test
    void 조정한_초안을_확정하면_자료의_식별자를_담은_확정_이벤트가_나간다(ApplicationEvents events) {
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대에는 뗀석기를 썼다.")
        );

        sectionManager.confirm(MATERIAL_ID, adjustedSections);

        assertThat(events.stream(SectionsConfirmedEvent.class)).containsExactly(
            new SectionsConfirmedEvent(MATERIAL_ID)
        );
    }

}
