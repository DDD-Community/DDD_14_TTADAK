package com.ttadak.section.implement;

import com.ttadak.section.domain.CharacterCount;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.SplitCheck;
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

    /**
     * 나누기 요청은 최대 2번이다. 요청이 실패하거나, 결과 검사에 걸리거나, 줄바꿈이 사라지면 다시 요청한다. 더 나은 초안을 받지 못하면 줄바꿈이 사라진 초안을 돌려주고, 결과 검사를 통과한 초안이
     * 하나도 없으면 비어 있다.
     */
    public Optional<Draft> make(String sourceText) {
        Optional<Draft> draftWithoutLineBreaks = Optional.empty();
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            Optional<List<SplitSection>> splitSections = request(
                () -> sectionSplitter.split(sourceText),
                "나누기 요청",
                attempt
            );
            if (splitSections.isEmpty()) {
                continue;
            }
            Optional<Draft> draft = toDraftIfPassed(splitSections.get(), sourceText);
            if (draft.isEmpty()) {
                log.warn("[DraftMaker] 나누기 결과를 버림 - attempt={}, reason=결과 검사 실패", attempt);
                continue;
            }
            if (!draft.get().hasLostLineBreaks(sourceText)) {
                return draft;
            }
            log.warn("[DraftMaker] 줄바꿈이 사라진 나누기 결과 - attempt={}", attempt);
            if (draftWithoutLineBreaks.isEmpty()) {
                draftWithoutLineBreaks = draft;
            }
        }

        return draftWithoutLineBreaks;
    }

    /** 정제 요청이 두 번 실패하거나 결과 검사에 걸리면 정제하지 않은 원문과 자료의 이름으로 1회차를 대신 만들어, 언제나 초안을 돌려준다. */
    public Draft makeRefined(SplitSource splitSource) {
        String sourceText = splitSource.sourceText();
        Optional<SplitSection> refinedSection = requestWithRetry(() -> sectionSplitter.refine(sourceText), "정제 요청");
        if (refinedSection.isEmpty()) {
            return makeUnsplit(splitSource, "요청 실패");
        }

        Optional<Draft> draft = toDraftIfPassed(List.of(refinedSection.get()), sourceText);
        if (draft.isEmpty()) {
            return makeUnsplit(splitSource, "결과 검사 실패");
        }

        return draft.get();
    }

    /** AI 요청이 실패하면 한 번 더 요청한다. 두 번 모두 실패하면 비어 있다. */
    private <T> Optional<T> requestWithRetry(Supplier<T> call, String requestName) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            Optional<T> answer = request(call, requestName, attempt);
            if (answer.isPresent()) {
                return answer;
            }
        }
        return Optional.empty();
    }

    /** AI에 한 번 요청한다. 실패하면 비어 있다. */
    private <T> Optional<T> request(Supplier<T> call, String requestName, int attempt) {
        try {
            T answer = call.get();
            return Optional.of(answer);
        } catch (RuntimeException ex) {
            log.warn(
                "[DraftMaker] {} 실패 - attempt={}, error={}, rootCause={}",
                requestName,
                attempt,
                ex.getClass().getSimpleName(),
                rootCauseName(ex)
            );
            return Optional.empty();
        }
    }

    /** AI가 돌려준 회차를 고치고 원문의 앞부분을 되돌린 뒤 짧은 회차를 이웃과 합쳐 초안을 만들고, 결과 검사를 통과한 때에만 돌려준다. */
    private Optional<Draft> toDraftIfPassed(List<SplitSection> splitSections, String sourceText) {
        List<DraftSection> sections = splitSections.stream()
            .map(SplitSection::toDraftSection)
            .toList();
        Draft split = Draft.of(sections);
        Draft restored = split.withOpeningRestored(sourceText);
        Draft draft = restored.withShortSectionsMerged();
        SplitCheck check = draft.checkSplitOf(sourceText);
        if (!check.isPassed()) {
            log.warn(
                "[DraftMaker] 결과 검사 실패 - reason={}, splitSectionCount={}, sectionCount={}, characterCount={}, sourceLength={}",
                check,
                split.sections().size(),
                draft.sections().size(),
                draft.characterCount(),
                CharacterCount.of(sourceText)
            );
            return Optional.empty();
        }

        return Optional.of(draft);
    }

    /** 예외 메시지는 남기지 않는다. 응답을 읽지 못한 예외의 메시지에는 자료의 글이 들어 있는 경우가 있다. */
    private static String rootCauseName(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getClass().getSimpleName();
    }

    private Draft makeUnsplit(SplitSource splitSource, String reason) {
        log.warn("[DraftMaker] 1회차를 대신 만듦 - reason={}", reason);
        return Draft.unsplit(splitSource.materialTitle(), splitSource.sourceText());
    }

}
