package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.section.domain.Sections;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class SectionReaderTest {

    private static final Long MATERIAL_ID = 1L;
    private static final Long OTHER_MATERIAL_ID = 2L;

    private final SectionReader sectionReader;
    private final SectionRepository sectionRepository;

    @Covers("93:AC-1")
    @Test
    void 자료의_회차를_저장한_차례와_관계없이_순서대로_읽는다() {
        sectionRepository.saveAll(
            List.of(
                section(MATERIAL_ID, 2, "신석기 시대"),
                section(MATERIAL_ID, 1, "구석기 시대"),
                section(MATERIAL_ID, 3, "청동기 시대")
            )
        );

        Sections sections = sectionReader.findAll(MATERIAL_ID);

        assertThat(sections.sections())
            .extracting(SectionSummary::sectionOrder, SectionSummary::title)
            .containsExactly(tuple(1, "구석기 시대"), tuple(2, "신석기 시대"), tuple(3, "청동기 시대"));
    }

    @Covers("93:AC-1")
    @Test
    void 회차의_id와_키워드와_글자_수를_글_없이_읽는다() {
        Section saved = sectionRepository.save(section(MATERIAL_ID, 1, "구석기 시대"));

        Sections sections = sectionReader.findAll(MATERIAL_ID);

        assertThat(sections.sections()).containsExactly(
            new SectionSummary(saved.getId(), 1, "구석기 시대", List.of("도구"), saved.getCharacterCount())
        );
    }

    @Covers("93:AC-1")
    @Test
    void 다른_자료의_회차와_삭제된_회차는_읽지_않는다() {
        Section deleted = section(MATERIAL_ID, 2, "신석기 시대");
        deleted.delete(LocalDateTime.of(2026, 12, 10, 10, 0));
        sectionRepository.saveAll(
            List.of(
                section(MATERIAL_ID, 1, "구석기 시대"),
                deleted,
                section(OTHER_MATERIAL_ID, 1, "고조선")
            )
        );

        Sections sections = sectionReader.findAll(MATERIAL_ID);

        assertThat(sections.sections())
            .extracting(SectionSummary::title)
            .containsExactly("구석기 시대");
    }

    private static Section section(Long materialId, int sectionOrder, String title) {
        DraftSection draftSection = DraftSection.adjusted(title, List.of("도구"), title + "에는 도구를 썼다.");
        return Section.confirm(materialId, sectionOrder, draftSection);
    }

}
