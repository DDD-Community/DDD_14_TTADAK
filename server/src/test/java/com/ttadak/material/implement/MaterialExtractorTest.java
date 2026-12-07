package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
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
    // 글자 수 29 + 20 = 49. 줄바꿈은 세지 않는다 (LOG-410 글자 수)
    private static final String TEXT = "광합성은 빛 에너지를 화학 에너지로 바꾸는 과정이다.\n명반응은 틸라코이드 막에서 일어난다.";

    private final TextCleaner textCleaner;
    private final ParagraphProcessor paragraphProcessor;
    private final HeadingDetector headingDetector;
    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;

    @Covers("53:AC-1")
    @Test
    void 뽑기를_마치면_정리한_문단의_글자_수로_SPLITTING_상태가_된다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, null, files);

        extractor(new CountingTxtExtractor(0)).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(saved.getCharacterCount()).isEqualTo(49);
    }

    @Covers("53:AC-2")
    @Test
    void 파일이_여러_개면_모든_파일의_글자_수를_합친다() {
        // 20자, 22자라 파일 하나만으로는 30자 미만이다
        var files = List.of(file("1주차.txt", "명반응은 틸라코이드 막에서 일어난다."), file("2주차.txt", "암반응은 스트로마에서 일어나는 반응이다."));
        Material material = materialManager.upload(MEMBER_ID, null, files);

        extractor(new CountingTxtExtractor(0)).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(saved.getCharacterCount()).isEqualTo(20 + 22);
    }

    @Covers("53:AC-18")
    @Test
    void 인코딩을_판별하지_못하면_다시_시도하지_않고_ENCODING_FAILED로_실패한다() {
        byte[] unknownEncoding = {(byte) 0x80, (byte) 0x81, (byte) 0x82, (byte) 0x83,
            (byte) 0x84, (byte) 0x85, (byte) 0x86, (byte) 0x87};
        var files = List.of(new MaterialFile("1주차.txt", unknownEncoding, unknownEncoding.length));
        Material material = materialManager.upload(MEMBER_ID, null, files);
        var txtExtractor = new CountingTxtExtractor(0);

        extractor(txtExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
        assertThat(txtExtractor.calls).isEqualTo(1);
    }

    @Covers("53:AC-18")
    @Test
    void 서버_오류가_한_번_나면_처음부터_다시_뽑아_SPLITTING_상태가_된다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, null, files);
        var txtExtractor = new CountingTxtExtractor(1);

        extractor(txtExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(txtExtractor.calls).isEqualTo(2);
    }

    @Covers("53:AC-18")
    @Test
    void 다시_시도해도_서버_오류가_나면_EXTRACTION_FAILED로_실패한다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, null, files);
        var txtExtractor = new CountingTxtExtractor(2);

        extractor(txtExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(txtExtractor.calls).isEqualTo(2);
    }

    private MaterialExtractor extractor(TxtExtractor txtExtractor) {
        return new MaterialExtractor(txtExtractor, textCleaner, paragraphProcessor, headingDetector, materialManager);
    }

    private MaterialFile file(String fileName, String text) {
        byte[] content = text.getBytes(StandardCharsets.UTF_8);
        return new MaterialFile(fileName, content, content.length);
    }

    /** 부른 횟수를 세고, 앞의 몇 번은 서버 오류를 낸다. */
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
                throw new IllegalStateException("서버 오류");
            }
            return super.extract(content);
        }

    }

}
