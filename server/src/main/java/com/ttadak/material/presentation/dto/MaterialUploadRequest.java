package com.ttadak.material.presentation.dto;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewMaterialFile;
import com.ttadak.material.domain.InputType;
import com.ttadak.shared.error.CustomException;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public record MaterialUploadRequest(
    @Schema(description = "자료 이름. 앞뒤 공백을 지운 뒤 1~30자", example = "생물 정리")
    @NotNull(message = "자료 이름은 필수입니다.")
    @Size(min = 1, max = 30, message = "자료 이름은 1자 이상 30자 이하여야 합니다.")
    String title,

    @Schema(description = "입력 방식. 지금은 FILE만 받는다", example = "FILE")
    @NotNull(message = "입력 방식은 필수입니다.")
    InputType inputType,

    @ArraySchema(arraySchema = @Schema(description = "올릴 파일. 지금은 txt만, 최대 10개 받는다"), schema = @Schema(description = "txt 파일 하나", type = "string", format = "binary", example = "1주차.txt"))
    @NotEmpty(message = "파일은 1개 이상이어야 합니다.")
    List<MultipartFile> files
) {

    /** 자료 이름은 도메인과 같이 앞뒤 공백을 지운 길이로 검사한다 (R-MAT-1). */
    public MaterialUploadRequest {
        title = title == null ? null : title.strip();
    }

    /** 글 붙여넣기(TEXT)는 아직 받지 않는다. */
    public NewMaterial toNewMaterial() {
        if (inputType != InputType.FILE) {
            throw CustomException.validation("inputType", "지금은 파일만 올릴 수 있습니다.");
        }

        return NewMaterial.of(title, files.stream().map(MaterialUploadRequest::toNewMaterialFile).toList());
    }

    private static NewMaterialFile toNewMaterialFile(MultipartFile file) {
        try {
            return NewMaterialFile.of(file.getOriginalFilename(), file.getBytes());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

}
