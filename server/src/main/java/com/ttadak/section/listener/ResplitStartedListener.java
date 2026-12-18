package com.ttadak.section.listener;

import com.ttadak.section.application.SectionService;
import com.ttadak.section.domain.ResplitStartedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** 다시 나누기를 시작한 트랜잭션이 커밋된 뒤에 요청과 따로 그 나누기 방식으로 회차 나누기를 한다. 롤백되면 받지 않는다. */
@RequiredArgsConstructor
@Component
public class ResplitStartedListener {

    private final SectionService sectionService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void splitDraft(ResplitStartedEvent event) {
        sectionService.splitDraft(event.materialId(), event.splitMethod(), event.requestedAt());
    }

}
