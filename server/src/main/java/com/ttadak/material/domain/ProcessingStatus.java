package com.ttadak.material.domain;

import java.util.List;

public enum ProcessingStatus {

    EXTRACTING,
    SPLITTING,
    REFINING,
    DRAFT,
    CONFIRMED,
    FAILED;

    /** 1사이클의 내 자료 목록에 오는 처리 상태. 글 뽑는 중(EXTRACTING)은 오지 않는다(HOM-12). */
    public static final List<ProcessingStatus> LISTED = List.of(SPLITTING, REFINING, DRAFT, CONFIRMED);

}
