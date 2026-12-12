package com.ttadak.study.implement;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;

/**
 * 동시에 처리하는 문장 기록 요청의 자리를 센다. 자리는 회원마다 3개, 이 서버에서 5개다(ADR-0015, 2026-12-12 사용자 결정). 기다리는 요청이 DB 커넥션을 쥐므로, 자리가
 * 없으면 기다리지 않고 바로 거절하게 한다.
 */
@Component
public class SentenceRecordWriteLimiter {

    private static final int MAX_PER_MEMBER = 3;
    private static final int MAX_TOTAL = 5;

    private final Semaphore total = new Semaphore(MAX_TOTAL);
    private final Map<Long, Integer> countByMemberId = new ConcurrentHashMap<>();

    /** 자리를 얻으면 참이다. 얻은 자리는 일을 마친 뒤 {@link #release(Long)}로 돌려준다. */
    public boolean tryAcquire(Long memberId) {
        if (!total.tryAcquire()) {
            return false;
        }

        AtomicBoolean acquired = new AtomicBoolean();
        countByMemberId.compute(memberId, (id, count) -> {
            int current = count == null ? 0 : count;
            if (current >= MAX_PER_MEMBER) {
                return count;
            }
            acquired.set(true);
            return current + 1;
        });
        if (!acquired.get()) {
            total.release();
        }

        return acquired.get();
    }

    public void release(Long memberId) {
        countByMemberId.computeIfPresent(memberId, (id, count) -> count == 1 ? null : count - 1);
        total.release();
    }

}
