package com.ttadak.section.listener;

import com.ttadak.material.domain.MaterialExtractedEvent;
import com.ttadak.section.application.SectionService;
import com.ttadak.section.domain.SplitMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** 원문을 저장한 트랜잭션이 커밋된 뒤에 요청과 따로 회차 나누기를 시작한다. 롤백되면 받지 않는다. */
@RequiredArgsConstructor
@Component
public class MaterialExtractedListener {

    private final SectionService sectionService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void splitDraft(MaterialExtractedEvent event) {
        sectionService.splitDraft(event.materialId(), SplitMethod.AUTO, event.requestedAt());
    }

}
