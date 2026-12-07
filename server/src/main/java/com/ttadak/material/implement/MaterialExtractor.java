package com.ttadak.material.implement;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Paragraph;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 올린 파일에서 글을 뽑아 정리하고, 글자 수로 뽑기를 마친다. 업로드 요청을 기다리게 하지 않으려고 따로 실행한다. 뽑는 동안 DB 트랜잭션을 열지 않는다.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class MaterialExtractor {

    // 서버 오류는 한 번 더 처음부터 뽑는다 (LOG-208 실패)
    private static final int MAX_ATTEMPTS = 2;

    private final TxtExtractor txtExtractor;
    private final TextCleaner textCleaner;
    private final ParagraphProcessor paragraphProcessor;
    private final HeadingDetector headingDetector;
    private final MaterialManager materialManager;

    @Async
    public void extract(Long materialId, List<MaterialFile> files) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                materialManager.completeExtraction(materialId, countCharacters(files));
                return;
            } catch (EncodingNotDetectedException ex) {
                log.info("[MaterialExtractor] 인코딩 판별 실패 - materialId={}", materialId);
                materialManager.fail(materialId, FailureReason.ENCODING_FAILED);
                return;
            } catch (RuntimeException ex) {
                log.warn("[MaterialExtractor] 뽑기 오류 - materialId={}, attempt={}", materialId, attempt, ex);
            }
        }
        materialManager.fail(materialId, FailureReason.EXTRACTION_FAILED);
    }

    /**
     * 파일 이름의 자연 정렬 순서로 파일마다 문단을 만들고, 모든 문단의 글자 수를 더한다. 글자 수는 NFC 문자 하나가 한 글자이고 문단 사이의 줄바꿈은 세지
     * 않는다 (LOG-410 글자 수).
     */
    private int countCharacters(List<MaterialFile> files) {
        return FileNameOrder.sort(files)
            .stream()
            .flatMap(file -> paragraphs(file).stream())
            .mapToInt(paragraph -> paragraph.text().codePointCount(0, paragraph.text().length()))
            .sum();
    }

    private List<Paragraph> paragraphs(MaterialFile file) {
        String text = textCleaner.clean(txtExtractor.extract(file.content()));
        return headingDetector.detect(paragraphProcessor.process(text));
    }

}
