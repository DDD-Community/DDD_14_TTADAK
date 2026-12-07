package com.ttadak.member.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MemberReaderTest {

    private final MemberReader memberReader;
    private final MemberRepository memberRepository;

    @Covers("42:AC-1")
    @Test
    void 가입한_로그인_계정으로_찾으면_그_회원을_돌려준다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-other")
                .nickname("먼저온회원")
                .create()
        );
        Member registered = memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .nickname("따닥이")
                .create()
        );
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        Member found = memberReader.findForLogin(identity);

        assertThat(found.getId()).isEqualTo(registered.getId());
    }

    @Covers("42:AC-3")
    @Test
    void 가입하지_않은_로그인_계정으로_찾으면_가입이_필요하다는_이유로_거절된다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-other")
                .nickname("먼저온회원")
                .create()
        );
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        assertThatThrownBy(() -> memberReader.findForLogin(identity))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MEMBER_NOT_REGISTERED);
    }

    @Covers({"42:AC-9", "R-MEMBER-3"})
    @Test
    void 삭제_상태인_회원의_로그인_계정으로_찾으면_가입하지_않은_계정처럼_가입이_필요하다는_이유로_거절된다() {
        Member deleted = MemberFixture.member()
            .subject("google-subject-1")
            .nickname("탈퇴한회원")
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 7, 10, 0));
        memberRepository.save(deleted);
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        assertThatThrownBy(() -> memberReader.findForLogin(identity))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MEMBER_NOT_REGISTERED);
    }

    @Covers("73:AC-1")
    @Test
    void 회원_id로_찾으면_그_회원을_돌려준다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-other")
                .nickname("먼저온회원")
                .create()
        );
        Member registered = memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .nickname("따닥이")
                .create()
        );

        Member found = memberReader.find(registered.getId());

        assertThat(found.getId()).isEqualTo(registered.getId());
        assertThat(found.getNickname().value()).isEqualTo("따닥이");
    }

    @Covers("73:AC-4")
    @Test
    void 삭제_상태인_회원의_id로_찾으면_회원이_없는_것으로_거절된다() {
        Member deleted = MemberFixture.member()
            .nickname("탈퇴한회원")
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 7, 10, 0));
        memberRepository.save(deleted);

        assertThatThrownBy(() -> memberReader.find(deleted.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
    }

}
