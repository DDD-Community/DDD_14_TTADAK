package com.ttadak.material.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewMaterialFile;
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
import com.ttadak.shared.FakeSectionsDeletedListener;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MaterialServiceTest {

    private static final long MEMBER_ID = 1L;
    // 30자 이상이라 분량 안이다 (LOG-411 분량)
    private static final String TEXT = "광합성은 식물이 빛 에너지를 화학 에너지로 바꾸는 과정이다.";

    private final MaterialService materialService;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final SectionManager sectionManager;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;
    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;
    private final FakeSectionsDeletedListener sectionsDeletedListener;

    @BeforeEach
    void clearFakes() {
        sectionsDeletedListener.clear();
    }

    @Covers({"53:AC-1", "53:AC-2"})
    @Test
    void txt_파일을_올리면_글을_뽑는_중인_자료가_돌아오고_응답_뒤의_글_뽑기로_원문이_저장된다() {
        NewMaterial newMaterial = NewMaterial.of("생물", List.of(file("1주차.txt", TEXT)));

        Material material = materialService.upload(newMaterial, MEMBER_ID);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(materialContent -> assertThat(materialContent.getMaterialId()).isEqualTo(material.getId()));
    }

    @Covers("53:AC-10")
    @Test
    void 파일_검사에서_거절된_업로드는_자료를_만들지_않는다() {
        NewMaterial newMaterial = NewMaterial.of("생물", List.of(file("1주차.pdf", TEXT)));

        assertThatThrownBy(() -> materialService.upload(newMaterial, MEMBER_ID))
            .isInstanceOf(CustomException.class);

        assertThat(materialRepository.findAll()).isEmpty();
    }

    @Covers("174:AC-1")
    @Test
    void 확정한_자료를_지우면_자료와_자료_본문과_회차와_문장과_학습_기록과_문장_기록이_모두_같은_시각으로_삭제_상태가_된다() {
        Long materialId = confirmedMaterialWithStudyRecords();

        materialService.delete(MEMBER_ID, materialId);

        LocalDateTime deletedAt = materialRepository.findById(materialId).orElseThrow().getDeletedAt();
        assertThat(deletedAt).isNotNull();
        assertThat(allRecords()).hasSize(6).allSatisfy(records -> {
            assertThat(records).isNotEmpty().allSatisfy(record -> {
                assertThat(record.isDeleted()).isTrue();
                assertThat(record.getDeletedAt()).isEqualTo(deletedAt);
            });
        });
    }

    @Covers("174:AC-7")
    @Test
    void 회차_삭제_이벤트를_받는_쪽이_실패하면_자료와_자료_본문과_회차와_문장과_학습_기록과_문장_기록이_모두_삭제_상태가_아니다() {
        Long materialId = confirmedMaterialWithStudyRecords();
        sectionsDeletedListener.willFailOnce();

        assertThatThrownBy(() -> materialService.delete(MEMBER_ID, materialId))
            .isInstanceOf(IllegalStateException.class);

        assertThat(allRecords()).hasSize(6).allSatisfy(records -> {
            assertThat(records).isNotEmpty().noneMatch(BaseEntity::isDeleted);
        });
    }

    private Long confirmedMaterialWithStudyRecords() {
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

        return material.getId();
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

    private NewMaterialFile file(String fileName, String text) {
        return NewMaterialFile.of(fileName, text.getBytes(StandardCharsets.UTF_8));
    }

}
