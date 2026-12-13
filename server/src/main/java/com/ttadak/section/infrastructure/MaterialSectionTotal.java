package com.ttadak.section.infrastructure;

/** 자료 하나의 회차 수와 회차 글자 수의 합. */
public record MaterialSectionTotal(
    Long materialId,
    Long sectionCount,
    Long characterCount
) {

}
