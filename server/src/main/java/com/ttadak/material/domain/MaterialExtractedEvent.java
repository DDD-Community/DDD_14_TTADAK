package com.ttadak.material.domain;

import java.time.LocalDateTime;

/** 글 뽑기를 마치고 원문을 저장했다는 이벤트. 받는 쪽이 원문을 다시 읽도록 자료의 식별자와, 회차 나누기를 요청한 시각인 원문을 저장한 시각을 담는다. */
public record MaterialExtractedEvent(
    Long materialId,
    LocalDateTime requestedAt
) {

}
