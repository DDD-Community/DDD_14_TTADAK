package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.shared.AsyncIntegrationTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@AsyncIntegrationTest
class MaterialExtractionFlowTest {

    private static final long MEMBER_ID = 1L;
    // 30자 이상이라 분량 안이다
    private static final String TEXT = "광합성은 식물이 빛 에너지를 화학 에너지로 바꾸는 과정이다.";

    private final MaterialManager materialManager;
    private final MaterialExtractor materialExtractor;
    private final MaterialRepository materialRepository;
    private final FakeSectionSplitter sectionSplitter;

    @BeforeEach
    void clearSectionSplitter() {
        sectionSplitter.clear();
    }

    @Covers("129:AC-1")
    @Test
    void 올린_파일의_글_뽑기가_분량_안의_원문으로_끝나면_회차_나누기가_한_번_시작되어_자료가_DRAFT가_된다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        sectionSplitter.willAnswer(List.of(new SplitSection("광합성", List.of("빛 에너지"), TEXT)));

        materialExtractor.extract(material.getId(), files);

        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(materialRepository.findById(material.getId())).get()
                    .extracting(Material::getProcessingStatus)
                    .isEqualTo(ProcessingStatus.DRAFT)
            );
        assertThat(sectionSplitter.requests()).containsExactly(TEXT);
    }

    @Covers({"57:AC-1", "57:AC-5"})
    @Test
    void 글을_붙여넣으면_회차를_나누는_중인_자료를_돌려주고_회차_나누기가_한_번_시작되어_자료가_DRAFT가_된다() {
        sectionSplitter.willAnswer(List.of(new SplitSection("광합성", List.of("빛 에너지"), TEXT)));

        Material material = materialManager.paste(MEMBER_ID, "붙여넣은 글", TEXT);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(materialRepository.findById(material.getId())).get()
                    .extracting(Material::getProcessingStatus)
                    .isEqualTo(ProcessingStatus.DRAFT)
            );
        assertThat(sectionSplitter.requests()).containsExactly(TEXT);
    }

    @Covers("289:AC-1")
    @Test
    void 앞_8KB_뒤에_NUL_문자가_있는_txt를_올리면_NUL_문자를_뺀_원문이_저장되고_회차_나누기가_시작된다() {
        // 한글 한 글자는 3바이트라 NUL 문자는 앞 8KB 뒤에 있다
        String head = "가".repeat(3_000);
        var files = List.of(file("1주차.txt", head + "\0" + TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        sectionSplitter.willAnswer(List.of(new SplitSection("광합성", List.of("빛 에너지"), head + TEXT)));

        materialExtractor.extract(material.getId(), files);

        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(materialRepository.findById(material.getId())).get()
                    .extracting(Material::getProcessingStatus)
                    .isEqualTo(ProcessingStatus.DRAFT)
            );
        assertThat(materialRepository.findById(material.getId())).get()
            .extracting(Material::getCharacterCount)
            .isEqualTo(3_000 + TEXT.length());
        assertThat(sectionSplitter.requests()).containsExactly(head + TEXT);
    }

    private MaterialFile file(String fileName, String text) {
        byte[] content = text.getBytes(StandardCharsets.UTF_8);
        return new MaterialFile(fileName, content, content.length);
    }

}
