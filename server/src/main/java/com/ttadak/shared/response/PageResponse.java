package com.ttadak.shared.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record PageResponse<T>(
    @Schema(description = "이 페이지의 항목")
    List<T> content,

    @Schema(description = "다음 페이지가 있으면 true", example = "true")
    boolean hasNext
) {

    public static <T> PageResponse<T> of(List<T> content, boolean hasNext) {
        return PageResponse.<T>builder()
            .content(content)
            .hasNext(hasNext)
            .build();
    }

}
