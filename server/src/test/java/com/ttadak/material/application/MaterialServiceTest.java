package com.ttadak.material.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewMaterialFile;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.HoldableTaskExecutor;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** 통합 테스트는 따로 실행하는 뽑기를 같은 스레드에서 실행한다(SyncAsyncConfig). 멈춰 둔 실행기로 업로드가 뽑기를 기다리지 않는지 확인한다. */
@RequiredArgsConstructor
@IntegrationTest
class MaterialServiceTest {

    private static final long MEMBER_ID = 1L;

    private final MaterialService materialService;
    private final MaterialRepository materialRepository;
    private final HoldableTaskExecutor taskExecutor;

    @AfterEach
    void releaseTaskExecutor() {
        taskExecutor.release();
    }

    @Covers("53:AC-1")
    @Test
    void 파일을_올리면_뽑기를_기다리지_않고_뽑는_중인_자료로_돌아온다() {
        taskExecutor.hold();
        var newMaterial = NewMaterial
            .of(null, List.of(file("1주차.txt", "광합성은 빛 에너지를 화학 에너지로 바꾸는 과정이다.\n명반응은 틸라코이드 막에서 일어난다.")));

        Material material = materialService.upload(newMaterial, MEMBER_ID);

        assertThat(taskExecutor.heldTaskCount()).isEqualTo(1);
        assertThat(materialRepository.findById(material.getId()).orElseThrow().getProcessingStatus())
            .isEqualTo(ProcessingStatus.EXTRACTING);
    }

    @Covers("53:AC-1")
    @Test
    void txt_파일을_올리면_EXTRACTING으로_돌아오고_뽑기가_끝나면_SPLITTING이_된다() {
        var newMaterial = NewMaterial
            .of(null, List.of(file("1주차.txt", "광합성은 빛 에너지를 화학 에너지로 바꾸는 과정이다.\n명반응은 틸라코이드 막에서 일어난다.")));

        Material material = materialService.upload(newMaterial, MEMBER_ID);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
        assertThat(materialRepository.findById(material.getId()).orElseThrow().getProcessingStatus())
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers("53:AC-22")
    @Test
    void 뽑기_실행기가_가득_차면_업로드가_거절되고_저장된_자료는_뽑기_실패로_남는다() {
        taskExecutor.reject();
        var newMaterial = NewMaterial
            .of(null, List.of(file("1주차.txt", "광합성은 빛 에너지를 화학 에너지로 바꾸는 과정이다.\n명반응은 틸라코이드 막에서 일어난다.")));

        assertThatThrownBy(() -> materialService.upload(newMaterial, MEMBER_ID))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MATERIAL_UPLOAD_BUSY);

        assertThat(materialRepository.findAll()).singleElement()
            .satisfies(material -> {
                assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
                assertThat(material.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
            });
    }

    @Covers("53:AC-3")
    @Test
    void txt가_아닌_파일을_올리면_거절되고_자료가_저장되지_않는다() {
        var newMaterial = NewMaterial.of(null, List.of(file("1주차.hwp", "광합성은 빛 에너지를 화학 에너지로 바꾸는 과정이다.")));

        assertThatThrownBy(() -> materialService.upload(newMaterial, MEMBER_ID))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MATERIAL_INVALID_FILE_TYPE);

        assertThat(materialRepository.count()).isZero();
    }

    private NewMaterialFile file(String fileName, String text) {
        byte[] content = text.getBytes(StandardCharsets.UTF_8);
        return NewMaterialFile.of(fileName, content, content.length);
    }

}
