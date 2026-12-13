package com.ttadak.shared.page;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/** 페이지 번호와 크기로 목록을 자르는 조건이다. page는 1부터 센다. */
public record OffsetLimit(
    int page,
    int size
) {

    public static OffsetLimit of(int page, int size) {
        return new OffsetLimit(page, size);
    }

    public Pageable toPageable() {
        return PageRequest.of(page - 1, size);
    }

}
