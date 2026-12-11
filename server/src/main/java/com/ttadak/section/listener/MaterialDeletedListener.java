package com.ttadak.section.listener;

import com.ttadak.material.domain.MaterialDeletedEvent;
import com.ttadak.section.implement.SectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** 자료의 삭제와 같은 트랜잭션에서 그 자료의 회차와 문장을 지운다. 실패하면 자료의 삭제도 되돌린다. */
@RequiredArgsConstructor
@Component
public class MaterialDeletedListener {

    private final SectionManager sectionManager;

    @EventListener
    public void deleteSections(MaterialDeletedEvent event) {
        sectionManager.delete(event.materialId(), event.deletedAt());
    }

}
