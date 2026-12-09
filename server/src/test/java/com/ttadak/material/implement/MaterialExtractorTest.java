package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MaterialExtractorTest {

    private static final long MEMBER_ID = 1L;
    // 30자 이상이라 분량 안이다 (LOG-411 분량)
    private static final String TEXT = "광합성은 식물이 빛 에너지를 화학 에너지로 바꾸는 과정이다.";

    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;

    @Covers("53:AC-2")
    @Test
    void 글_뽑기가_끝나면_파일의_글이_원문의_파일별_글이_되고_자료는_회차를_나누는_중이_된다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingTxtExtractor(0)).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(new FileText(1, TEXT))
            );
    }

    @Covers("53:AC-3")
    @Test
    void 파일이_여러_개면_원문의_파일별_글이_파일_이름의_자연_정렬_순서다() {
        var files = List.of(file("10주차.txt", "셋째 " + TEXT), file("2주차.txt", "둘째"), file("1주차.txt", "첫째"));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingTxtExtractor(0)).extract(material.getId(), files);

        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(
                    new FileText(1, "첫째"),
                    new FileText(2, "둘째"),
                    new FileText(3, "셋째 " + TEXT)
                )
            );
    }

    @Covers("53:AC-12")
    @Test
    void 인코딩을_판별하지_못하면_다시_뽑지_않고_인코딩_실패로_자료가_실패한다() {
        byte[] unknownEncoding = {(byte) 0xFF, (byte) 0xFF};
        var files = List.of(new MaterialFile("1주차.txt", unknownEncoding, unknownEncoding.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var txtExtractor = new CountingTxtExtractor(0);

        extractor(txtExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
        assertThat(txtExtractor.calls).isEqualTo(1);
    }

    @Covers("53:AC-13")
    @Test
    void 앞_8KB에_0x00이_있으면_다시_뽑지_않고_인코딩_실패로_자료가_실패한다() {
        byte[] utf16 = TEXT.getBytes(StandardCharsets.UTF_16LE);
        var files = List.of(new MaterialFile("1주차.txt", utf16, utf16.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var txtExtractor = new CountingTxtExtractor(0);

        extractor(txtExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
        assertThat(txtExtractor.calls).isEqualTo(1);
    }

    @Covers("53:AC-17")
    @Test
    void 글_뽑기에서_예외가_한_번_나면_처음부터_다시_뽑아_글_뽑기를_마친다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var txtExtractor = new CountingTxtExtractor(1);

        extractor(txtExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(txtExtractor.calls).isEqualTo(2);
    }

    @Covers("53:AC-17")
    @Test
    void 다시_뽑아도_예외가_나면_글_뽑기_실패로_자료가_실패한다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var txtExtractor = new CountingTxtExtractor(2);

        extractor(txtExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(txtExtractor.calls).isEqualTo(2);
    }

    private MaterialExtractor extractor(TxtExtractor txtExtractor) {
        return new MaterialExtractor(List.of(txtExtractor), materialManager);
    }

    private MaterialFile file(String fileName, String text) {
        byte[] content = text.getBytes(StandardCharsets.UTF_8);
        return new MaterialFile(fileName, content, content.length);
    }

    /** 부른 횟수를 세고, 앞의 몇 번은 예외를 낸다. */
    private static final class CountingTxtExtractor extends TxtExtractor {

        private final int failures;
        private int calls;

        private CountingTxtExtractor(int failures) {
            this.failures = failures;
        }

        @Override
        public String extract(byte[] content) {
            calls++;
            if (calls <= failures) {
                throw new IllegalStateException("글 뽑기 오류");
            }
            return super.extract(content);
        }

    }

}
