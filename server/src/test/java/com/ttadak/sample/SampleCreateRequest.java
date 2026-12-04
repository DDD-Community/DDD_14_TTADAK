package com.ttadak.sample;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SampleCreateRequest(
    @Schema(description = "샘플 이름", example = "예시")
    @NotBlank(message = "이름은 비어 있을 수 없습니다.")
    String name,

    @Schema(description = "재고. 0 이상", example = "10")
    @Min(value = 0, message = "재고는 0 이상이어야 합니다.")
    int stock,

    @Schema(description = "가격. 0 이상", example = "1000")
    @Min(value = 0, message = "금액은 0 이상이어야 합니다.")
    int price
) {

}
