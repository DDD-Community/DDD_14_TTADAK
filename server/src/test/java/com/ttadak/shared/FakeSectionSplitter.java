package com.ttadak.shared;

import com.ttadak.section.implement.SectionSplitter;
import com.ttadak.section.implement.SplitSection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** 회차 나누기(AI) 대신 쓰는 fake. 준비한 응답을 차례로 돌려주고, 받은 원문과 불린 때의 트랜잭션 여부, 부른 스레드의 이름을 기록한다. */
public class FakeSectionSplitter implements SectionSplitter {

    private final Deque<Supplier<List<SplitSection>>> answers = new ArrayDeque<>();
    private final List<String> requests = new ArrayList<>();
    private final List<Boolean> transactionActives = new ArrayList<>();
    private final List<String> threadNames = new ArrayList<>();

    public void willAnswer(List<SplitSection> sections) {
        answers.add(() -> sections);
    }

    public void willFail() {
        answers.add(() -> {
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
        answers.clear();
        requests.clear();
        transactionActives.clear();
        threadNames.clear();
    }

    @Override
    public List<SplitSection> split(String sourceText) {
        requests.add(sourceText);
        transactionActives.add(TransactionSynchronizationManager.isActualTransactionActive());
        threadNames.add(Thread.currentThread().getName());
        if (answers.isEmpty()) {
            throw new IllegalStateException("준비한 응답이 없습니다");
        }

        return answers.poll().get();
    }

}
