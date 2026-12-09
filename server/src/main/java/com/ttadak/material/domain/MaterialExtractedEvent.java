package com.ttadak.material.domain;

/** 글 뽑기를 마치고 원문을 저장했다는 이벤트. 받는 쪽이 원문을 다시 읽도록 자료의 식별자만 담는다. */
public record MaterialExtractedEvent(
    Long materialId
) {

}
