package com.ttadak.section.domain;

import java.time.LocalDateTime;

/** 다시 나누기를 시작했다는 이벤트. 받는 쪽이 원문을 다시 읽도록 자료의 식별자, 저장하지 않는 나누기 방식, 다시 나누기를 요청한 시각을 담는다. */
public record ResplitStartedEvent(
    Long materialId,
    SplitMethod splitMethod,
    LocalDateTime requestedAt
) {

}
