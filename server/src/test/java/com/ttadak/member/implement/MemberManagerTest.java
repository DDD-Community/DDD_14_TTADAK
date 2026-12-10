package com.ttadak.member.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.member.infrastructure.ConsentRepository;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@RequiredArgsConstructor
@IntegrationTest
class MemberManagerTest {

    private final MemberManager memberManager;
    private final MemberRepository memberRepository;
    private final ConsentRepository consentRepository;

    @Covers({"137:AC-1", "138:AC-1"})
    @Test
    void 처음_온_신원이면_이메일과_로그인_계정으로_회원이_저장되고_약관_동의는_저장되지_않는다() {
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        Member member = memberManager.findOrSignUp(identity);

        Member saved = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(saved.getEmail()).isEqualTo("ttadak@gmail.com");
        assertThat(saved.getSocialAccount()).isEqualTo(new SocialAccount(SocialProvider.GOOGLE, "google-subject-1"));
        assertThat(consentRepository.count()).isZero();
    }

    @Covers({"138:AC-2", "R-MEMBER-3"})
    @Test
    void 이미_회원인_신원이면_그_회원을_돌려주고_회원이_늘지_않는다() {
        Member registered = memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .create()
        );
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        Member member = memberManager.findOrSignUp(identity);

        assertThat(member.getId()).isEqualTo(registered.getId());
        assertThat(memberRepository.count()).isEqualTo(1);
    }

    @Test
    void 삭제_상태인_회원의_로그인_계정이면_충돌로_거절되고_회원이_늘지_않는다() {
        Member deleted = MemberFixture.member()
            .subject("google-subject-1")
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 7, 10, 0));
        memberRepository.save(deleted);
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        assertThatThrownBy(() -> memberManager.findOrSignUp(identity))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_CONFLICT);

        assertThat(memberRepository.count()).isEqualTo(1);
    }

    @Covers({"75:AC-1", "138:AC-5", "R-MEMBER-6"})
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void 이메일이_없거나_비어_있는_처음_온_신원은_거절되고_회원이_저장되지_않는다(String email) {
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", email);

        assertThatThrownBy(() -> memberManager.findOrSignUp(identity))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);

        assertThat(memberRepository.count()).isZero();
    }

}
