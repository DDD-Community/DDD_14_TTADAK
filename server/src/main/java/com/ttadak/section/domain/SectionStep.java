package com.ttadak.section.domain;

/** 회차의 단계 하나와 그 상태. */
public record SectionStep(
    Activity activity,
    StepStatus status
) {

}
