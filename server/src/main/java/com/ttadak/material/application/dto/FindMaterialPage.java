package com.ttadak.material.application.dto;

import com.ttadak.material.implement.MaterialSort;
import com.ttadak.shared.page.OffsetLimit;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record FindMaterialPage(
    MaterialSort sort,
    OffsetLimit offsetLimit
) {

    public static FindMaterialPage of(MaterialSort sort, OffsetLimit offsetLimit) {
        return FindMaterialPage.builder()
            .sort(sort)
            .offsetLimit(offsetLimit)
            .build();
    }

}
