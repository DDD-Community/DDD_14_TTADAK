package com.ttadak.material.domain;

import java.time.LocalDateTime;

/** 자료를 지웠다는 이벤트. 받는 쪽은 삭제와 같은 트랜잭션에서 받아 자기 기록을 같은 시각으로 지우고, 실패하면 삭제도 되돌린다. */
public record MaterialDeletedEvent(
    Long materialId,
    LocalDateTime deletedAt
) {

}
