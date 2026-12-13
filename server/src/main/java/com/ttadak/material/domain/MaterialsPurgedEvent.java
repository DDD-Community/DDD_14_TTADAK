package com.ttadak.material.domain;

import java.util.List;

/** 자료를 DB에서 지운다는 이벤트. 받는 쪽은 정리와 같은 트랜잭션에서 받아 그 자료들에 딸린 자기 행을 지우고, 실패하면 정리도 되돌린다. */
public record MaterialsPurgedEvent(
    List<Long> materialIds
) {

    public MaterialsPurgedEvent {
        materialIds = List.copyOf(materialIds);
    }

}
