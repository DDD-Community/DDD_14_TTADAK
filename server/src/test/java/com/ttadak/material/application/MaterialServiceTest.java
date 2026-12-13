package com.ttadak.material.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.material.application.dto.FindMaterialPage;
import com.ttadak.material.application.dto.MaterialCards;
import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewMaterialFile;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialCard;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.implement.MaterialSort;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.page.OffsetLimit;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MaterialServiceTest {

    private static final long MEMBER_ID = 1L;
    private static final String FIRST_TEXT = "구석기 시대에는 뗀석기를 썼다.";
    private static final String SECOND_TEXT = "신석기 시대에는 간석기를 썼다.";
    private static final String THIRD_TEXT = "청동기 시대에는 청동기를 썼다.";
    // 30자 이상이라 분량 안이다
    private static final String TEXT = "광합성은 식물이 빛 에너지를 화학 에너지로 바꾸는 과정이다.";

    private final MaterialService materialService;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final SectionRepository sectionRepository;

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
        NewMaterial newMaterial = NewMaterial.of("생물", List.of(file("1주차.hwp", TEXT)));

        assertThatThrownBy(() -> materialService.upload(newMaterial, MEMBER_ID))
            .isInstanceOf(CustomException.class);

        assertThat(materialRepository.findAll()).isEmpty();
    }

    private NewMaterialFile file(String fileName, String text) {
        return NewMaterialFile.of(fileName, text.getBytes(StandardCharsets.UTF_8));
    }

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

        MaterialCards materialCards = materialService.findMaterials(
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

    private Material saveConfirmedMaterial(String title) {
        return materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .title(title)
                .processingStatus(ProcessingStatus.CONFIRMED)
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
