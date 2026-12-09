package com.ttadak.member.presentation;

import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.auth.presentation.dto.TokenResponse;
import com.ttadak.member.application.MemberService;
import com.ttadak.member.domain.Member;
import com.ttadak.member.presentation.dto.MemberNicknameChangeRequest;
import com.ttadak.member.presentation.dto.MemberNicknameResponse;
import com.ttadak.member.presentation.dto.MemberProfileResponse;
import com.ttadak.member.presentation.dto.MemberSignUpRequest;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/members")
@RequiredArgsConstructor
@RestController
class MemberController extends MemberControllerDocs {

    private final MemberService memberService;

    @Override
    @PostMapping
    public ApiResponse<TokenResponse> signUp(@Valid @RequestBody MemberSignUpRequest request) {
        IssuedTokens tokens = memberService.signUp(
            request.toNewSocialAccount(),
            request.toNewMemberProfile(),
            request.toNewConsent()
        );

        return ApiResponse.success(TokenResponse.from(tokens));
    }

    @Override
    @GetMapping("/me")
    public ApiResponse<MemberProfileResponse> findProfile(@AuthMember Long memberId) {
        Member member = memberService.findProfile(memberId);

        return ApiResponse.success(MemberProfileResponse.from(member));
    }

    @Override
    @PatchMapping("/me/nickname")
    public ApiResponse<MemberNicknameResponse> changeNickname(
        @AuthMember Long memberId,
        @Valid @RequestBody MemberNicknameChangeRequest request
    ) {
        Member member = memberService.changeNickname(memberId, request.toUpdateNickname());

        return ApiResponse.success(MemberNicknameResponse.from(member));
    }

}
