package com.ttadak.material.presentation.dto;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.ttadak.material.domain.InputType;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

class MaterialUploadRequestTest {

    @Test
    void 올린_파일을_읽지_못하면_서버_내부_오류로_거절된다() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        given(file.getOriginalFilename()).willReturn("1주차.txt");
        given(file.getBytes()).willThrow(new IOException("임시 파일을 읽지 못함"));
        var request = new MaterialUploadRequest("생물", InputType.FILE, List.of(file));

        assertThatThrownBy(request::toNewMaterial)
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR);
    }

}
