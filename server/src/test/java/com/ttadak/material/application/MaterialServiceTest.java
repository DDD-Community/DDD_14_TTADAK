package com.ttadak.material.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewMaterialFile;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

    private NewMaterialFile file(String fileName, String text) {
        return NewMaterialFile.of(fileName, text.getBytes(StandardCharsets.UTF_8));
    }

}
