package com.ttadak.section.domain;

/** 자료의 회차를 확정했다는 이벤트. 받는 쪽은 확정과 같은 트랜잭션에서 받아, 실패하면 확정도 되돌린다. */
public record SectionsConfirmedEvent(
    Long materialId
) {

}
