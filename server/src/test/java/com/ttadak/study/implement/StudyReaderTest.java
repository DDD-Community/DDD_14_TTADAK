package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class StudyReaderTest {

    private static final Long MEMBER_ID = 1L;
    private static final Long KOREAN_ID = 10L;
    private static final Long WORLD_ID = 20L;
    private static final Long ORIENTAL_ID = 30L;

    private final StudyReader studyReader;
    private final SectionRepository sectionRepository;
    private final StudyRecordRepository studyRecordRepository;

    @Covers("175:AC-1")
    @Test
    void 진행_중인_판이나_완료한_판이_있는_자료를_찾는다() {
        Section korean = saveSection(KOREAN_ID, 1);
        Section world = saveSection(WORLD_ID, 1);
        saveStudyRecord(korean, null);
        saveStudyRecord(world, LocalDateTime.of(2026, 12, 11, 10, 0));

        Set<Long> startedMaterialIds = studyReader.findStartedMaterialIds(List.of(KOREAN_ID, WORLD_ID));

        assertThat(startedMaterialIds).containsExactlyInAnyOrder(KOREAN_ID, WORLD_ID);
    }

    @Covers("175:AC-2")
    @Test
    void 학습_기록이_없는_자료는_찾지_않는다() {
        saveSection(KOREAN_ID, 1);

        Set<Long> startedMaterialIds = studyReader.findStartedMaterialIds(List.of(KOREAN_ID));

        assertThat(startedMaterialIds).isEmpty();
    }

    @Covers("175:AC-3")
    @Test
    void 학습_기록이_있는_자료만_찾고_받지_않은_자료의_학습_기록은_섞지_않는다() {
        Section koreanFirst = saveSection(KOREAN_ID, 1);
        Section koreanSecond = saveSection(KOREAN_ID, 2);
        saveSection(WORLD_ID, 1);
        Section oriental = saveSection(ORIENTAL_ID, 1);
        saveStudyRecord(koreanFirst, null);
        saveStudyRecord(koreanSecond, null);
        saveStudyRecord(oriental, null);

        Set<Long> startedMaterialIds = studyReader.findStartedMaterialIds(List.of(KOREAN_ID, WORLD_ID));

        assertThat(startedMaterialIds).containsExactly(KOREAN_ID);
    }

    @Covers("175:AC-2")
    @Test
    void 삭제한_학습_기록만_있는_자료는_찾지_않는다() {
        Section korean = saveSection(KOREAN_ID, 1);
        StudyRecord deleted = StudyRecordFixture.studyRecord()
            .memberId(MEMBER_ID)
            .sectionId(korean.getId())
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 11, 11, 0));
        studyRecordRepository.save(deleted);

        Set<Long> startedMaterialIds = studyReader.findStartedMaterialIds(List.of(KOREAN_ID));

        assertThat(startedMaterialIds).isEmpty();
    }

    @Covers("175:AC-2")
    @Test
    void 삭제한_회차의_학습_기록만_있는_자료는_찾지_않는다() {
        Section korean = saveSection(KOREAN_ID, 1);
        saveStudyRecord(korean, null);
        korean.delete(LocalDateTime.of(2026, 12, 11, 11, 0));
        sectionRepository.save(korean);

        Set<Long> startedMaterialIds = studyReader.findStartedMaterialIds(List.of(KOREAN_ID));

        assertThat(startedMaterialIds).isEmpty();
    }

    @Test
    void 받은_자료가_없으면_찾은_자료도_없다() {
        Set<Long> startedMaterialIds = studyReader.findStartedMaterialIds(List.of());

        assertThat(startedMaterialIds).isEmpty();
    }

    private Section saveSection(Long materialId, int sectionOrder) {
        DraftSection draftSection = DraftSection.adjusted("회차", List.of("가"), "가".repeat(700));

        return sectionRepository.save(Section.confirm(materialId, sectionOrder, draftSection));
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

}
