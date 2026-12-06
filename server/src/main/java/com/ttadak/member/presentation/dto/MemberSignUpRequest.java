package com.ttadak.member.presentation.dto;

import com.ttadak.member.application.dto.NewConsent;
import com.ttadak.member.application.dto.NewMemberProfile;
import com.ttadak.member.application.dto.NewSocialAccount;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.domain.TermsType;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Set;

public record MemberSignUpRequest(
    @Schema(description = "로그인 종류. 지금은 GOOGLE만 받는다", example = "GOOGLE")
    @NotNull(message = "로그인 종류는 필수입니다.")
    SocialProvider provider,

    @Schema(description = "로그인 종류의 라이브러리가 준 ID 토큰", example = "eyJhbGciOiJSUzI1NiIs...")
    @NotBlank(message = "ID 토큰은 필수입니다.")
    String idToken,

    @Schema(description = "닉네임. 한글 완성형, 영문, 숫자로 2~10자", example = "따닥이")
    @NotNull(message = "닉네임은 필수입니다.")
    @Pattern(regexp = "^[가-힣a-zA-Z0-9]{2,10}$", message = "닉네임은 한글, 영문, 숫자로 2~10자까지 쓸 수 있어요.")
    String nickname,

    @ArraySchema(arraySchema = @Schema(description = "동의한 약관 종류의 목록. 필수 약관 세 종류가 모두 있어야 한다"), schema = @Schema(description = "약관 종류", example = "AGE_14_OR_OVER"))
    @NotNull(message = "약관 동의는 필수입니다.")
    @RequiredTermsAgreed(message = "필수 약관에 모두 동의해 주세요.")
    List<@NotNull(message = "약관 종류는 비어 있을 수 없습니다.") TermsType> consents
) {

    public NewSocialAccount toNewSocialAccount() {
        return NewSocialAccount.of(provider, idToken);
    }

    public NewMemberProfile toNewMemberProfile() {
        return NewMemberProfile.from(nickname);
    }

    public NewConsent toNewConsent() {
        return NewConsent.from(Set.copyOf(consents));
    }

}
