package com.ttadak.shared.security;

import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 액세스 토큰의 확인을 실제 서버로 확인하는 테스트 전용 보호 API. 첫 실제 보호 API가 생기면 지운다. */
@RestController
@RequestMapping("/probe")
class AuthMemberProbeController {

    @GetMapping("/member")
    public ApiResponse<Long> findMember(@AuthMember Long memberId) {
        return ApiResponse.success(memberId);
    }

}
