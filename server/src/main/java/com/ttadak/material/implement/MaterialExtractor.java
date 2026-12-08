package com.ttadak.material.implement;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileText;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 업로드에 응답한 뒤 올린 파일에서 글을 뽑아 글 뽑기를 마친다. 뽑는 동안 DB 트랜잭션을 열지 않는다.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class MaterialExtractor {

    // 파일의 문제가 아닌 예외는 처음부터 한 번 더 뽑는다 (LOG-208 실패)
    private static final int MAX_ATTEMPTS = 2;

    private final TxtExtractor txtExtractor;
    private final MaterialManager materialManager;

    @Async
    public void extract(Long materialId, List<MaterialFile> files) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                materialManager.completeExtraction(materialId, extractContent(files));
                return;
            } catch (EncodingNotDetectedException ex) {
                materialManager.failExtraction(materialId, FailureReason.ENCODING_FAILED);
                return;
            } catch (RuntimeException ex) {
                log.warn("[MaterialExtractor] 글 뽑기 오류 - materialId={}, attempt={}", materialId, attempt, ex);
            }
        }
        materialManager.failExtraction(materialId, FailureReason.EXTRACTION_FAILED);
    }

    /** 파일 이름의 자연 정렬 순서로 파일마다 글을 뽑아 원문을 만든다. 순번은 원본 파일의 순번과 같다. */
    private List<FileText> extractContent(List<MaterialFile> files) {
        List<MaterialFile> orderedFiles = FileNameOrder.sort(files);
        return IntStream.range(0, orderedFiles.size())
            .mapToObj(index -> new FileText(index + 1, txtExtractor.extract(orderedFiles.get(index).content())))
            .toList();
    }

}
