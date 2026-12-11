package com.ttadak.section.domain;

import java.util.List;

/** 회차를 DB에서 지운다는 이벤트. 받는 쪽은 정리와 같은 트랜잭션에서 받아 자기 행을 지우고, 실패하면 정리도 되돌린다. */
public record SectionsPurgedEvent(
    List<Long> sectionIds
) {

    public SectionsPurgedEvent {
        sectionIds = List.copyOf(sectionIds);
    }

}
