package com.ttadak.material.presentation.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.ttadak.material.application.dto.NewPastedMaterial;
import com.ttadak.material.domain.InputType;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.web.multipart.MultipartFile;

class MaterialUploadRequestTest {

    @Test
    void 올린_파일을_읽지_못하면_서버_내부_오류로_거절된다() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        given(file.getOriginalFilename()).willReturn("1주차.txt");
        given(file.getBytes()).willThrow(new IOException("임시 파일을 읽지 못함"));
        var request = new MaterialUploadRequest("생물", InputType.FILE, List.of(file), null);

        assertThatThrownBy(request::toNewMaterial)
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR);
    }

    @Covers("57:AC-8")
    @ParameterizedTest
    @NullAndEmptySource
    void 파일_없이_파일로_올리면_파일_필드로_거절된다(List<MultipartFile> files) {
        var request = new MaterialUploadRequest("생물", InputType.FILE, files, null);

        assertThatThrownBy(request::toNewMaterial)
            .isInstanceOf(CustomException.class)
            .satisfies(
                ex -> assertThat(((CustomException) ex).getErrors())
                    .containsExactly(new FieldViolation("files", "파일은 1개 이상이어야 합니다."))
            );
    }

    @Test
    void 붙여넣은_글은_자료_이름과_함께_그대로_넘긴다() {
        var request = new MaterialUploadRequest("생물", InputType.TEXT, null, "  세포는 생물의 기본 단위다.\n");

        NewPastedMaterial newPastedMaterial = request.toNewPastedMaterial();

        assertThat(newPastedMaterial.title()).isEqualTo("생물");
        assertThat(newPastedMaterial.text()).isEqualTo("  세포는 생물의 기본 단위다.\n");
    }

    @Covers("57:AC-7")
    @ParameterizedTest
    @NullAndEmptySource
    void 글_없이_붙여넣으면_글_필드로_거절된다(String text) {
        var request = new MaterialUploadRequest("생물", InputType.TEXT, null, text);

        assertThatThrownBy(request::toNewPastedMaterial)
            .isInstanceOf(CustomException.class)
            .satisfies(
                ex -> assertThat(((CustomException) ex).getErrors())
                    .containsExactly(new FieldViolation("text", "붙여넣을 글은 필수입니다."))
            );
    }

}
