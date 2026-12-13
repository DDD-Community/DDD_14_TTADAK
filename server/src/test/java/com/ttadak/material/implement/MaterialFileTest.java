package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import org.junit.jupiter.api.Test;

class MaterialFileTest {

    @Covers("208:AC-11")
    @Test
    void 받는_형식이_아닌_파일의_형식을_읽으면_파일_이름_없이_서버_내부_오류가_난다() {
        byte[] content = "가".getBytes();
        var file = new MaterialFile("노트.hwp", content, content.length);

        CustomException exception = catchThrowableOfType(CustomException.class, file::format);

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR);
        assertThat(exception.getMessage()).doesNotContain("노트");
    }

}
