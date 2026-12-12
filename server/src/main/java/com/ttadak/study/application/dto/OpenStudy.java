package com.ttadak.study.application.dto;

import com.ttadak.study.domain.Activity;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record OpenStudy(
    Long sectionId,
    Activity activity
) {

    public static OpenStudy of(Long sectionId, Activity activity) {
        return OpenStudy.builder()
            .sectionId(sectionId)
            .activity(activity)
            .build();
    }

}
