package com.ttadak.member.presentation;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.ttadak.member.application.MemberService;
import com.ttadak.member.domain.Member;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@RequiredArgsConstructor
@ControllerSliceTest(MemberController.class)
class MemberControllerTest {

    private final MockMvcTester mvcTester;

    @MockitoBean
    private MemberService memberService;

    @Covers("137:AC-2")
    @Test
    void 내_정보를_조회하면_회원_id_이메일_로그인_종류_가입한_시각을_받고_닉네임은_받지_않는다() {
        Member member = MemberFixture.member().create();
        ReflectionTestUtils.setField(member, "id", 7L);
        ReflectionTestUtils.setField(member, "createdAt", LocalDateTime.of(2026, 12, 7, 10, 30, 15, 123_456_000));
        given(memberService.findProfile(7L)).willReturn(member);

        mvcTester.get()
            .uri("/api/members/me")
            .with(jwt().jwt(jwt -> jwt.subject("7")))
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.memberId", v -> v.assertThat().isEqualTo(7))
            .hasPathSatisfying("$.data.email", v -> v.assertThat().isEqualTo("ttadak@gmail.com"))
            .hasPathSatisfying("$.data.provider", v -> v.assertThat().isEqualTo("GOOGLE"))
            .hasPathSatisfying("$.data.createdAt", v -> v.assertThat().isEqualTo("2026-12-07T10:30:15"))
            .doesNotHavePath("$.data.nickname");
    }

    @Covers("73:AC-2")
    @Test
    void 인증_정보_없이_내_정보를_조회하면_로그인이_필요하다는_이유로_거절된다() {
        mvcTester.get()
            .uri("/api/members/me")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
        then(memberService).shouldHaveNoInteractions();
    }

}
