package com.ttadak.section.implement;

import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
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
        Optional<List<SplitSection>> answer = request(() -> sectionSplitter.split(sourceText), "나누기 요청");
        if (answer.isEmpty()) {
            return Optional.empty();
        }

        return checked(answer.get(), sourceText);
    }

    /** 정제 요청이 두 번 실패하거나 결과 검사에 걸리면 정제하지 않은 원문과 자료의 이름으로 1회차를 대신 만들어, 언제나 초안을 돌려준다. */
    public Draft makeRefined(SplitSource splitSource) {
        String sourceText = splitSource.sourceText();
        Optional<SplitSection> answer = request(() -> sectionSplitter.refine(sourceText), "정제 요청");
        if (answer.isEmpty()) {
            return unsplit(splitSource, "요청 실패");
        }

        Optional<Draft> draft = checked(List.of(answer.get()), sourceText);
        if (draft.isEmpty()) {
            return unsplit(splitSource, "결과 검사 실패");
        }

        return draft.get();
    }

    private <T> Optional<T> request(Supplier<T> call, String requestName) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                T answer = call.get();
                return Optional.of(answer);
            } catch (RuntimeException ex) {
                log.warn(
                    "[DraftMaker] {} 실패 - attempt={}, error={}",
                    requestName,
                    attempt,
                    ex.getClass().getSimpleName()
                );
            }
        }
        return Optional.empty();
    }

    /** AI가 나눈 회차를 고치고 결과 검사를 통과하면 초안이 된다. */
    private Optional<Draft> checked(List<SplitSection> answer, String sourceText) {
        List<DraftSection> sections = answer.stream()
            .map(SplitSection::toDraftSection)
            .toList();
        Draft draft = Draft.of(sections);
        if (!draft.isSplitOf(sourceText)) {
            log.warn("[DraftMaker] 결과 검사 실패 - sectionCount={}", sections.size());
            return Optional.empty();
        }

        return Optional.of(draft);
    }

    private Draft unsplit(SplitSource splitSource, String reason) {
        log.warn("[DraftMaker] 1회차를 대신 만듦 - reason={}", reason);
        return Draft.unsplit(splitSource.materialTitle(), splitSource.sourceText());
    }

}
