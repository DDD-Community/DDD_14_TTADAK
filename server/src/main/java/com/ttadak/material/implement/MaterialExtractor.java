package com.ttadak.material.implement;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.FileText;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 업로드에 응답한 뒤 올린 파일에서 글을 뽑아 글 뽑기를 마친다. 뽑는 동안 DB 트랜잭션을 열지 않는다. 비동기 실행, 다시 뽑기, 성공과 실패의 저장은 자료 하나
 * 단위로 여기서 하고, 파일 하나의 글은 그 파일 형식의 {@link FileTextExtractor}가 뽑는다.
 */
@Slf4j
@Component
public class MaterialExtractor {

    // 파일의 문제가 아닌 예외는 처음부터 한 번 더 뽑는다
    private static final int MAX_ATTEMPTS = 2;

    private final Map<FileFormat, FileTextExtractor> extractors;
    private final MaterialManager materialManager;

    public MaterialExtractor(List<FileTextExtractor> extractors, MaterialManager materialManager) {
        this.extractors = extractors.stream()
            .flatMap(extractor -> extractor.formats().stream().map(format -> Map.entry(format, extractor)))
            .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
        this.materialManager = materialManager;
    }

    /**
     * 파일 이름의 자연 정렬 순서로 파일마다 글을 뽑아 원문을 만든다. 순번은 원본 파일의 순번과 같다. 파일의 문제로 뽑지 못하면 다시 뽑지 않고, 그 파일의 순번과
     * 실패 이유로 글 뽑기 실패를 저장한다 (R-MAT-9).
     */
    @Async
    public void extract(Long materialId, List<MaterialFile> files) {
        List<MaterialFile> orderedFiles = FileNameSorter.sort(files);
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            List<FileText> content = new ArrayList<>();
            try {
                for (MaterialFile file : orderedFiles) {
                    content.add(new FileText(content.size() + 1, extractText(file)));
                }
                materialManager.completeExtraction(materialId, content);
                return;
            } catch (UnextractableFileException ex) {
                // 뽑지 못한 파일의 순번은 뽑은 파일의 수 + 1이다
                int fileSequence = content.size() + 1;
                // 원인을 남겨, 파일이 정말 깨졌는지 우리 코드의 버그인지 가릴 수 있게 한다. 파일 이름은 남기지 않는다
                log.info(
                    "[MaterialExtractor] 파일의 문제로 글 뽑기 실패 - materialId={}, fileSequence={}, reason={}",
                    materialId,
                    fileSequence,
                    ex.reason(),
                    ex
                );
                materialManager.failExtractionOnFile(materialId, ex.reason(), fileSequence);
                return;
            } catch (RuntimeException ex) {
                log.warn("[MaterialExtractor] 글 뽑기 오류 - materialId={}, attempt={}", materialId, attempt, ex);
            }
        }
        materialManager.failExtraction(materialId, FailureReason.EXTRACTION_FAILED);
    }

    /**
     * 뽑은 글을 {@link TextCleaner}로 정리해 돌려준다. 받는 형식에는 글 뽑기를 맡을 곳이 있다. 없으면 고칠 버그라서 `DEFAULT_INTERNAL_ERROR`를
     * 던진다.
     */
    private String extractText(MaterialFile file) {
        FileFormat format = file.format();
        FileTextExtractor extractor = extractors.get(format);
        if (extractor == null) {
            throw new CustomException(
                ErrorCode.DEFAULT_INTERNAL_ERROR,
                "글을 뽑을 곳이 없는 형식 - fileName=" + file.fileName() + ", format=" + format
            );
        }
        String text = extractor.extract(file.content());
        return TextCleaner.clean(text);
    }

}
