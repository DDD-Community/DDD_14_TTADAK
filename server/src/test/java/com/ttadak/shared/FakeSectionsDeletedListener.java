package com.ttadak.shared;

import com.ttadak.section.domain.SectionsDeletedEvent;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.context.event.EventListener;

/**
 * 회차 삭제 이벤트를 진짜 리스너(학습 기록 지우기)와 함께 받는 fake. 삭제와 같은 트랜잭션에서 받고, 시키면 다음 한 번을 실패해 삭제를 되돌린다. 실패 설정은 한 번 쓰면 풀려서 다른 테스트로 넘어가지
 * 않는다.
 */
public class FakeSectionsDeletedListener {

    private final AtomicBoolean failing = new AtomicBoolean(false);

    public void willFailOnce() {
        failing.set(true);
    }

    public void clear() {
        failing.set(false);
    }

    @EventListener
    public void receive(SectionsDeletedEvent event) {
        if (failing.getAndSet(false)) {
            throw new IllegalStateException("회차 삭제 이벤트 처리 실패");
        }
    }

}
