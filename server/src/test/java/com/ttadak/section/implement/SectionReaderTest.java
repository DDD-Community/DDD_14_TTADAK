package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.material.domain.Material;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.section.domain.Sections;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class SectionReaderTest {

    private static final Long MATERIAL_ID = 1L;
    private static final Long OTHER_MATERIAL_ID = 2L;
    private static final Long MEMBER_ID = 1L;
    private static final Long OTHER_MEMBER_ID = 2L;

    private final SectionReader sectionReader;
    private final SectionRepository sectionRepository;
    private final MaterialRepository materialRepository;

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

    @Covers("163:AC-1")
    @Test
    void 회원의_자료의_회차를_찾는다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .create()
        );
        Section saved = sectionRepository.save(section(material.getId(), 1, "구석기 시대"));

        Section found = sectionReader.find(MEMBER_ID, saved.getId());

        assertThat(found.getTitle()).isEqualTo("구석기 시대");
    }

    @Covers("163:AC-5")
    @Test
    void 없는_회차는_찾지_못한다() {
        assertThatThrownBy(() -> sectionReader.find(MEMBER_ID, 999L))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("163:AC-5")
    @Test
    void 삭제된_회차는_찾지_못한다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .create()
        );
        Section deleted = section(material.getId(), 1, "구석기 시대");
        deleted.delete(LocalDateTime.of(2026, 12, 12, 10, 0));
        sectionRepository.save(deleted);

        assertThatThrownBy(() -> sectionReader.find(MEMBER_ID, deleted.getId()))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("163:AC-5")
    @Test
    void 삭제된_자료의_회차는_찾지_못한다() {
        Material deletedMaterial = MaterialFixture.material()
            .memberId(MEMBER_ID)
            .create();
        deletedMaterial.delete(LocalDateTime.of(2026, 12, 12, 10, 0));
        materialRepository.save(deletedMaterial);
        Section saved = sectionRepository.save(section(deletedMaterial.getId(), 1, "구석기 시대"));

        assertThatThrownBy(() -> sectionReader.find(MEMBER_ID, saved.getId()))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("163:AC-5")
    @Test
    void 다른_회원의_회차는_찾지_못한다() {
        Material othersMaterial = materialRepository.save(
            MaterialFixture.material()
                .memberId(OTHER_MEMBER_ID)
                .create()
        );
        Section saved = sectionRepository.save(section(othersMaterial.getId(), 1, "구석기 시대"));

        assertThatThrownBy(() -> sectionReader.find(MEMBER_ID, saved.getId()))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    private static Section section(Long materialId, int sectionOrder, String title) {
        DraftSection draftSection = DraftSection.adjusted(title, List.of("도구"), title + "에는 도구를 썼다.");
        return Section.confirm(materialId, sectionOrder, draftSection);
    }

}
