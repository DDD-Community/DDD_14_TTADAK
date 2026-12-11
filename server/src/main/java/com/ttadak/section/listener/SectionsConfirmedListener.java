package com.ttadak.section.listener;

import com.ttadak.section.domain.SectionsConfirmedEvent;
import com.ttadak.section.implement.SentenceManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** 확정과 같은 트랜잭션에서 자료의 회차마다 문장을 만든다. 실패하면 확정도 되돌린다. */
@RequiredArgsConstructor
@Component
public class SectionsConfirmedListener {

    private final SentenceManager sentenceManager;

    @EventListener
    public void confirmSentences(SectionsConfirmedEvent event) {
        sentenceManager.confirm(event.materialId());
    }

}
