package com.ttadak.member.presentation.dto;

import com.ttadak.member.application.dto.UpdateNickname;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record MemberNicknameChangeRequest(
    @Schema(description = "바꿀 닉네임. 한글 완성형, 영문, 숫자로 2~10자", example = "새따닥이")
    @NotNull(message = "닉네임은 필수입니다.")
    String nickname
) {

    public UpdateNickname toUpdateNickname() {
        return UpdateNickname.from(nickname);
    }

}
