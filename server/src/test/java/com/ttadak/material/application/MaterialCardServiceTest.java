package com.ttadak.material.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.material.application.dto.FindMaterialPage;
import com.ttadak.material.application.dto.MaterialCards;
import com.ttadak.material.domain.ButtonState;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialCard;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.implement.MaterialSort;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.page.OffsetLimit;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MaterialCardServiceTest {

    private static final long MEMBER_ID = 1L;
    private static final String FIRST_TEXT = "구석기 시대에는 뗀석기를 썼다.";
    private static final String SECOND_TEXT = "신석기 시대에는 간석기를 썼다.";
    private static final String THIRD_TEXT = "청동기 시대에는 청동기를 썼다.";

    private final MaterialCardService materialCardService;
    private final MaterialRepository materialRepository;
    private final SectionRepository sectionRepository;
    private final StudyRecordRepository studyRecordRepository;

    @Covers({"172:AC-7", "172:AC-11"})
    @Test
    void 자료_목록을_조회하면_자료_한_페이지의_순서와_다음_페이지_여부를_지킨_자료_카드를_돌려준다() {
        Material korean = saveConfirmedMaterial("고려사");
        Material world = saveConfirmedMaterial("삼국사");
        saveConfirmedMaterial("조선사");
        sectionRepository.saveAll(
            List.of(
                confirmedSection(korean.getId(), 1, FIRST_TEXT),
                confirmedSection(korean.getId(), 2, SECOND_TEXT),
                confirmedSection(world.getId(), 1, THIRD_TEXT)
            )
        );

        MaterialCards materialCards = materialCardService.findMaterials(
            MEMBER_ID,
            FindMaterialPage.of(MaterialSort.TITLE, OffsetLimit.of(1, 2))
        );

        assertThat(materialCards.cards())
            .extracting(card -> card.material().getTitle(), MaterialCard::sectionCount, MaterialCard::characterCount)
            .containsExactly(
                tuple("고려사", 2, FIRST_TEXT.length() + SECOND_TEXT.length()),
                tuple("삼국사", 1, THIRD_TEXT.length())
            );
        assertThat(materialCards.hasNext()).isTrue();
    }

    @Covers({"175:AC-1", "175:AC-2", "175:AC-3"})
    @Test
    void 자료_목록을_조회하면_학습_기록이_있는_확정한_자료만_이어서_하기이고_자료_한_페이지의_순서를_지킨다() {
        Material korean = saveConfirmedMaterial("고려사");
        Material world = saveConfirmedMaterial("삼국사");
        Material joseon = saveConfirmedMaterial("조선사");
        List<Section> sections = sectionRepository.saveAll(
            List.of(
                confirmedSection(korean.getId(), 1, FIRST_TEXT),
                confirmedSection(world.getId(), 1, SECOND_TEXT),
                confirmedSection(joseon.getId(), 1, THIRD_TEXT)
            )
        );
        saveStudyRecord(sections.get(0), LocalDateTime.of(2026, 12, 11, 10, 0));
        saveStudyRecord(sections.get(2), null);

        MaterialCards materialCards = materialCardService.findMaterials(
            MEMBER_ID,
            FindMaterialPage.of(MaterialSort.TITLE, OffsetLimit.of(1, 10))
        );

        assertThat(materialCards.cards())
            .extracting(card -> card.material().getTitle(), MaterialCard::buttonState)
            .containsExactly(
                tuple("고려사", ButtonState.CONTINUE),
                tuple("삼국사", ButtonState.START),
                tuple("조선사", ButtonState.CONTINUE)
            );
    }

    @Covers("172:AC-12")
    @Test
    void 목록에_올_자료가_없으면_자료_카드가_없고_다음_페이지도_없다() {
        MaterialCards materialCards = materialCardService.findMaterials(
            MEMBER_ID,
            FindMaterialPage.of(MaterialSort.TITLE, OffsetLimit.of(1, 10))
        );

        assertThat(materialCards.cards()).isEmpty();
        assertThat(materialCards.hasNext()).isFalse();
    }

    private Material saveConfirmedMaterial(String title) {
        return materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .title(title)
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create()
        );
    }

    private void saveStudyRecord(Section section, LocalDateTime completedAt) {
        studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(MEMBER_ID)
                .sectionId(section.getId())
                .completedAt(completedAt)
                .create()
        );
    }

    private static Section confirmedSection(Long materialId, int sectionOrder, String content) {
        DraftSection draftSection = DraftSection.adjusted(
            "선사 시대",
            List.of("시대"),
            content
        );

        return Section.confirm(materialId, sectionOrder, draftSection);
    }

}
