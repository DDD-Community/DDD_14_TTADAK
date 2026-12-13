package com.ttadak.material.presentation.dto;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewMaterialFile;
import com.ttadak.material.application.dto.NewPastedMaterial;
import com.ttadak.material.domain.InputType;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public record MaterialUploadRequest(
    @Schema(description = "자료 이름. 앞뒤 공백을 지운 뒤 1~30자", example = "생물 정리")
    @NotNull(message = "자료 이름은 필수입니다.")
    String title,

    @Schema(description = "입력 방식. FILE은 파일 올리기, TEXT는 텍스트 붙여넣기다", example = "FILE")
    @NotNull(message = "입력 방식은 필수입니다.")
    InputType inputType,

    @ArraySchema(arraySchema = @Schema(description = "올릴 파일. FILE이면 필수다. 지금은 txt, md(.md, .markdown), docx, pdf만, 최대 10개 받는다. TEXT면 쓰지 않는다"), schema = @Schema(description = "txt, md, docx, pdf 파일 하나", type = "string", format = "binary", example = "1주차.txt"))
    List<MultipartFile> files,

    @Schema(description = "붙여넣은 글. TEXT면 필수다. 줄바꿈을 빼고 30자 이상 100,000자 이하. FILE이면 쓰지 않는다", example = "세포는 생물을 이루는 기본 단위다. 모든 생물은 하나 이상의 세포로 이루어져 있다.")
    String text
) {

    public NewMaterial toNewMaterial() {
        if (files == null || files.isEmpty()) {
            throw CustomException.validation("files", "파일은 1개 이상이어야 합니다.");
        }

        return NewMaterial.of(title, files.stream().map(MaterialUploadRequest::toNewMaterialFile).toList());
    }

    public NewPastedMaterial toNewPastedMaterial() {
        if (text == null || text.isEmpty()) {
            throw CustomException.validation("text", "붙여넣을 글은 필수입니다.");
        }

        return NewPastedMaterial.of(title, text);
    }

    /** 서버에 받아 둔 파일을 읽지 못한 것은 클라이언트가 고칠 수 없어 서버 내부 오류다. */
    private static NewMaterialFile toNewMaterialFile(MultipartFile file) {
        try {
            return NewMaterialFile.of(file.getOriginalFilename(), file.getBytes());
        } catch (IOException ex) {
            throw new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, ex);
        }
    }

}
