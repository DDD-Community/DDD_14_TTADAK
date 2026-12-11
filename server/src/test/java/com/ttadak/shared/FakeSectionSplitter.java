package com.ttadak.shared;

import com.ttadak.section.implement.SectionSplitter;
import com.ttadak.section.implement.SplitSection;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 회차 나누기(AI) 대신 쓰는 fake. 나누기와 정제의 응답을 따로 준비해 차례로 돌려준다. 준비하지 않은 요청은 실패한다. 받은 원문과 불린 때의 트랜잭션
 * 여부, 부른 스레드의 이름을 기록한다.
 */
public class FakeSectionSplitter implements SectionSplitter {

    private final Deque<Supplier<List<SplitSection>>> splitAnswers = new ConcurrentLinkedDeque<>();
    private final Deque<Supplier<SplitSection>> refineAnswers = new ConcurrentLinkedDeque<>();
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private final List<Boolean> transactionActives = new CopyOnWriteArrayList<>();
    private final List<String> threadNames = new CopyOnWriteArrayList<>();

    public void willAnswer(List<SplitSection> sections) {
        splitAnswers.add(() -> sections);
    }

    public void willFail() {
        splitAnswers.add(() -> {
            throw new IllegalStateException("AI 요청 실패");
        });
    }

    public void willAnswerRefine(SplitSection section) {
        refineAnswers.add(() -> section);
    }

    /** {@code release}가 열릴 때까지 기다렸다가 답한다. 5초 안에 열리지 않으면 실패한다. */
    public void willAnswerRefineAfter(CountDownLatch release, SplitSection section) {
        refineAnswers.add(() -> {
            awaitRelease(release);
            return section;
        });
    }

    /** 요청을 받으면 {@code requested}를 열고, {@code release}가 열릴 때까지 기다렸다가 답한다. */
    public void willAnswerRefineAfter(CountDownLatch requested, CountDownLatch release, SplitSection section) {
        refineAnswers.add(() -> {
            requested.countDown();
            awaitRelease(release);
            return section;
        });
    }

    public void willFailRefine() {
        refineAnswers.add(() -> {
            throw new IllegalStateException("AI 요청 실패");
        });
    }

    public List<String> requests() {
        return List.copyOf(requests);
    }

    public List<Boolean> transactionActives() {
        return List.copyOf(transactionActives);
    }

    public List<String> threadNames() {
        return List.copyOf(threadNames);
    }

    public void clear() {
        splitAnswers.clear();
        refineAnswers.clear();
        requests.clear();
        transactionActives.clear();
        threadNames.clear();
    }

    @Override
    public List<SplitSection> split(String sourceText) {
        return answer(sourceText, splitAnswers);
    }

    @Override
    public SplitSection refine(String sourceText) {
        return answer(sourceText, refineAnswers);
    }

    private <T> T answer(String sourceText, Deque<Supplier<T>> answers) {
        requests.add(sourceText);
        transactionActives.add(TransactionSynchronizationManager.isActualTransactionActive());
        threadNames.add(Thread.currentThread().getName());
        if (answers.isEmpty()) {
            throw new IllegalStateException("준비한 응답이 없습니다");
        }

        return answers.poll().get();
    }

    private static void awaitRelease(CountDownLatch release) {
        try {
            if (!release.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("응답을 놓아주지 않았습니다");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("응답을 기다리다 중단됐습니다", ex);
        }
    }

}
