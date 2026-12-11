package com.ttadak.material.infrastructure;

/** 자료 본문의 초안에서 회차 수만 읽은 값. 초안의 글은 읽지 않는다. */
public record DraftSectionCount(
    Long materialId,
    Integer sectionCount
) {
}
