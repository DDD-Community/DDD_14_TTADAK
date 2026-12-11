package com.ttadak.section.listener;

import com.ttadak.material.domain.MaterialsPurgedEvent;
import com.ttadak.section.implement.SectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** 자료의 정리와 같은 트랜잭션에서 그 자료의 회차와 문장의 행을 지운다. 실패하면 자료의 정리도 되돌린다. */
@RequiredArgsConstructor
@Component
public class MaterialsPurgedListener {

    private final SectionManager sectionManager;

    @EventListener
    public void purgeSections(MaterialsPurgedEvent event) {
        sectionManager.purge(event.materialIds());
    }

}
