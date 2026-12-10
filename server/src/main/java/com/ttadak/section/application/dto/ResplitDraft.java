package com.ttadak.section.application.dto;

import com.ttadak.section.domain.SplitMethod;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record ResplitDraft(
    Long materialId,
    SplitMethod splitMethod
) {

    public static ResplitDraft of(Long materialId, SplitMethod splitMethod) {
        return ResplitDraft.builder()
            .materialId(materialId)
            .splitMethod(splitMethod)
            .build();
    }

}
