package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.implement.AdjustedSection;
import com.ttadak.section.implement.SectionManager;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionsPurgedListener;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MaterialPurgeFlowTest {

    private static final long MEMBER_ID = 1L;
    private static final LocalDateTime DELETED_AT = LocalDateTime.of(2026, 12, 11, 10, 0);

    private final MaterialManager materialManager;
    private final MaterialPurgeProperties purgeProperties;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final SectionManager sectionManager;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;
    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;
    private final FakeSectionsPurgedListener sectionsPurgedListener;

    @BeforeEach
    void clearFakes() {
        sectionsPurgedListener.clear();
    }

    @Covers("184:AC-1")
    @Test
    void 삭제한_확정_자료를_정리하면_자료와_자료_본문과_회차와_문장과_학습_기록과_문장_기록의_행이_모두_없다() {
        saveDeletedMaterialWithStudyRecords();
        LocalDateTime purgeTime = DELETED_AT.plus(purgeProperties.retention());

        materialManager.purgeDeleted(purgeTime);

        assertThat(allRecords()).hasSize(6).allSatisfy(records -> assertThat(records).isEmpty());
    }

    @Covers("184:AC-6")
    @Test
    void 회차_정리_이벤트를_받는_쪽이_실패하면_자료와_자료_본문과_회차와_문장과_학습_기록과_문장_기록의_행이_모두_그대로다() {
        saveDeletedMaterialWithStudyRecords();
        LocalDateTime purgeTime = DELETED_AT.plus(purgeProperties.retention());
        sectionsPurgedListener.willFailOnce();

        assertThatThrownBy(() -> materialManager.purgeDeleted(purgeTime))
            .isInstanceOf(IllegalStateException.class);

        assertThat(allRecords()).hasSize(6).allSatisfy(records -> assertThat(records).isNotEmpty());
    }

    private void saveDeletedMaterialWithStudyRecords() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );
        List<AdjustedSection> adjustedSections = List.of(
            new AdjustedSection("구석기", List.of("구석기"), "구석기 시대에는 뗀석기를 썼다.")
        );
        List<Section> sections = sectionManager.confirm(material.getId(), adjustedSections);
        Long sectionId = sections.getFirst().getId();
        Sentence sentence = sentenceRepository.findAll().getFirst();
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(sectionId)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecord.getId())
                .sentenceId(sentence.getId())
                .create()
        );
        materialManager.delete(MEMBER_ID, material.getId(), DELETED_AT);
    }

    private Stream<List<? extends BaseEntity>> allRecords() {
        return Stream.of(
            materialRepository.findAll(),
            materialContentRepository.findAll(),
            sectionRepository.findAll(),
            sentenceRepository.findAll(),
            studyRecordRepository.findAll(),
            sentenceRecordRepository.findAll()
        );
    }

}
