package com.ttadak.section.implement;

import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 원문을 나눈 결과로 초안을 만든다. 나누기는 AI의 응답을 기다리므로 트랜잭션 안에서 부르지 않는다. */
@Slf4j
@RequiredArgsConstructor
@Component
public class DraftMaker {

    private static final int MAX_ATTEMPTS = 2;

    private final SectionSplitter sectionSplitter;

    /** 나누기 요청이 두 번 실패하거나 결과 검사에 걸리면 비어 있다. */
    public Optional<Draft> make(String sourceText) {
        Optional<List<SplitSection>> splitSections = requestSplit(sourceText);
        if (splitSections.isEmpty()) {
            return Optional.empty();
        }

        return toDraft(splitSections.get(), sourceText);
    }

    private Optional<List<SplitSection>> requestSplit(String sourceText) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                List<SplitSection> splitSections = sectionSplitter.split(sourceText);
                return Optional.of(splitSections);
            } catch (RuntimeException ex) {
                log.warn("[DraftMaker] 나누기 요청 실패 - attempt={}, error={}", attempt, ex.getClass().getSimpleName());
            }
        }
        return Optional.empty();
    }

    private Optional<Draft> toDraft(List<SplitSection> splitSections, String sourceText) {
        List<DraftSection> sections = splitSections.stream()
            .map(section -> DraftSection.fromAi(section.title(), section.keywords(), section.content()))
            .toList();
        Draft draft = Draft.of(sections);
        if (!draft.isSplitOf(sourceText)) {
            log.warn("[DraftMaker] 결과 검사 실패 - sectionCount={}", splitSections.size());
            return Optional.empty();
        }

        return Optional.of(draft);
    }

}
