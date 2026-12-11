package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionText;
import com.ttadak.section.domain.SectionsConfirmedEvent;
import com.ttadak.section.domain.SectionsDeletedEvent;
import com.ttadak.section.domain.SectionsPurgedEvent;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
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
    private static final LocalDateTime DELETED_AT = LocalDateTime.of(2026, 12, 11, 10, 0);

    private final SectionManager sectionManager;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;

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

    @Covers("174:AC-1")
    @Test
    void 자료의_회차를_지우면_그_자료의_회차와_문장이_넘긴_시각으로_삭제_상태가_된다() {
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대 " + "가".repeat(600)),
            new AdjustedSection("신석기", List.of("신석기"), "신석기 시대 " + "나".repeat(700))
        );
        sectionManager.confirm(MATERIAL_ID, adjustedSections);

        sectionManager.delete(MATERIAL_ID, DELETED_AT);

        assertThat(sectionRepository.findAll()).hasSize(2).allSatisfy(section -> {
            assertThat(section.isDeleted()).isTrue();
            assertThat(section.getDeletedAt()).isEqualTo(DELETED_AT);
        });
        assertThat(sentenceRepository.findAll()).isNotEmpty().allSatisfy(sentence -> {
            assertThat(sentence.isDeleted()).isTrue();
            assertThat(sentence.getDeletedAt()).isEqualTo(DELETED_AT);
        });
    }

    @Covers("174:AC-1")
    @Test
    void 자료의_회차를_지우면_그_회차의_식별자_전부와_지운_시각을_담은_회차_삭제_이벤트가_한_번_나간다(ApplicationEvents events) {
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대 " + "가".repeat(600)),
            new AdjustedSection("신석기", List.of("신석기"), "신석기 시대 " + "나".repeat(700))
        );
        List<Section> sections = sectionManager.confirm(MATERIAL_ID, adjustedSections);

        sectionManager.delete(MATERIAL_ID, DELETED_AT);

        assertThat(events.stream(SectionsDeletedEvent.class)).singleElement().satisfies(event -> {
            assertThat(event.sectionIds()).containsExactlyInAnyOrderElementsOf(
                sections.stream().map(Section::getId).toList()
            );
            assertThat(event.deletedAt()).isEqualTo(DELETED_AT);
        });
    }

    @Covers("174:AC-2")
    @Test
    void 자료의_회차를_지워도_다른_자료의_회차와_문장은_삭제_상태가_아니다() {
        Long otherMaterialId = 2L;
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대에는 뗀석기를 썼다.")
        );
        sectionManager.confirm(MATERIAL_ID, adjustedSections);
        List<Section> otherSections = sectionManager.confirm(otherMaterialId, adjustedSections);
        Long otherSectionId = otherSections.getFirst().getId();

        sectionManager.delete(MATERIAL_ID, DELETED_AT);

        assertThat(sectionRepository.findById(otherSectionId).orElseThrow().isDeleted()).isFalse();
        assertThat(sentenceRepository.findAll())
            .filteredOn(sentence -> sentence.getSectionId().equals(otherSectionId))
            .isNotEmpty()
            .noneMatch(Sentence::isDeleted);
    }

    @Covers("174:AC-3")
    @Test
    void 회차가_없는_자료의_회차를_지우면_회차_삭제_이벤트가_나가지_않는다(ApplicationEvents events) {
        sectionManager.delete(MATERIAL_ID, DELETED_AT);

        assertThat(events.stream(SectionsDeletedEvent.class)).isEmpty();
    }

    @Covers("184:AC-1")
    @Test
    void 자료의_회차를_정리하면_그_자료들의_회차와_문장의_행이_없다() {
        Long otherMaterialId = 2L;
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대 " + "가".repeat(600)),
            new AdjustedSection("신석기", List.of("신석기"), "신석기 시대 " + "나".repeat(700))
        );
        sectionManager.confirm(MATERIAL_ID, adjustedSections);
        sectionManager.confirm(otherMaterialId, adjustedSections);

        sectionManager.purge(List.of(MATERIAL_ID, otherMaterialId));

        assertThat(sectionRepository.findAll()).isEmpty();
        assertThat(sentenceRepository.findAll()).isEmpty();
    }

    @Covers("184:AC-1")
    @Test
    void 자료의_회차를_정리하면_그_회차의_식별자_전부를_담은_회차_정리_이벤트가_한_번_나간다(ApplicationEvents events) {
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대 " + "가".repeat(600)),
            new AdjustedSection("신석기", List.of("신석기"), "신석기 시대 " + "나".repeat(700))
        );
        List<Section> sections = sectionManager.confirm(MATERIAL_ID, adjustedSections);

        sectionManager.purge(List.of(MATERIAL_ID));

        assertThat(events.stream(SectionsPurgedEvent.class)).singleElement()
            .satisfies(
                event -> assertThat(event.sectionIds()).containsExactlyInAnyOrderElementsOf(
                    sections.stream().map(Section::getId).toList()
                )
            );
    }

    @Covers("184:AC-4")
    @Test
    void 자료의_회차를_정리해도_다른_자료의_회차와_문장의_행은_그대로다() {
        Long otherMaterialId = 2L;
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대에는 뗀석기를 썼다.")
        );
        sectionManager.confirm(MATERIAL_ID, adjustedSections);
        List<Section> otherSections = sectionManager.confirm(otherMaterialId, adjustedSections);
        Long otherSectionId = otherSections.getFirst().getId();

        sectionManager.purge(List.of(MATERIAL_ID));

        assertThat(sectionRepository.findAll()).extracting(Section::getId).containsExactly(otherSectionId);
        assertThat(sentenceRepository.findAll()).isNotEmpty()
            .allMatch(sentence -> sentence.getSectionId().equals(otherSectionId));
    }

    @Covers("184:AC-5")
    @Test
    void 회차가_없는_자료의_회차를_정리하면_회차_정리_이벤트가_나가지_않는다(ApplicationEvents events) {
        sectionManager.purge(List.of(MATERIAL_ID));

        assertThat(events.stream(SectionsPurgedEvent.class)).isEmpty();
    }

}
