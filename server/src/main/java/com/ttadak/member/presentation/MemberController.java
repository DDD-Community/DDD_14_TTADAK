package com.ttadak.member.presentation;

import com.ttadak.member.application.MemberService;
import com.ttadak.member.domain.Member;
import com.ttadak.member.presentation.dto.MemberProfileResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/members")
@RequiredArgsConstructor
@RestController
class MemberController extends MemberControllerDocs {

    private final MemberService memberService;

    @Override
    @GetMapping("/me")
    public ApiResponse<MemberProfileResponse> findProfile(@AuthMember Long memberId) {
        Member member = memberService.findProfile(memberId);

        return ApiResponse.success(MemberProfileResponse.from(member));
    }

}
