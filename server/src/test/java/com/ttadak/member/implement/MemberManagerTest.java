package com.ttadak.member.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.Consent;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.domain.TermsType;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.member.infrastructure.ConsentRepository;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@RequiredArgsConstructor
@IntegrationTest
class MemberManagerTest {

    private static final Set<TermsType> ALL_TERMS = EnumSet.allOf(TermsType.class);

    private final MemberManager memberManager;
    private final MemberRepository memberRepository;
    private final ConsentRepository consentRepository;

    @Covers("41:AC-1")
    @Test
    void 처음_온_사람이_가입하면_닉네임과_이메일과_로그인_계정이_저장된다() {
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        Member member = memberManager.signUp(identity, "따닥이", ALL_TERMS);

        Member saved = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(saved.getNickname().value()).isEqualTo("따닥이");
        assertThat(saved.getEmail()).isEqualTo("ttadak@gmail.com");
        assertThat(saved.getSocialAccount()).isEqualTo(new SocialAccount(SocialProvider.GOOGLE, "google-subject-1"));
    }

    @Covers({"41:AC-1", "R-MEMBER-4"})
    @Test
    void 처음_온_사람이_가입하면_필수_약관_3개의_동의가_회원과_함께_저장된다() {
        Member member = memberManager.signUp(identity("google-subject-1"), "따닥이", ALL_TERMS);

        assertThat(consentRepository.findAll())
            .allSatisfy(consent -> assertThat(consent.getMemberId()).isEqualTo(member.getId()))
            .extracting(Consent::getTermsType)
            .containsExactlyInAnyOrderElementsOf(ALL_TERMS);
    }

    @Covers({"41:AC-5", "R-MEMBER-3"})
    @Test
    void 이미_회원인_로그인_계정으로_가입하면_거절되고_아무것도_저장되지_않는다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .nickname("먼저온회원")
                .create()
        );
        var identity = identity("google-subject-1");

        assertThatThrownBy(() -> memberManager.signUp(identity, "새닉네임", ALL_TERMS))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MEMBER_ALREADY_REGISTERED);

        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(consentRepository.count()).isZero();
    }

    @Covers({"42:AC-10", "R-MEMBER-3"})
    @Test
    void 삭제_상태인_회원의_로그인_계정으로_가입하면_이미_회원이라는_이유가_아닌_충돌로_거절되고_아무것도_저장되지_않는다() {
        Member deleted = MemberFixture.member()
            .subject("google-subject-1")
            .nickname("탈퇴한회원")
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 7, 10, 0));
        memberRepository.save(deleted);
        var identity = identity("google-subject-1");

        assertThatThrownBy(() -> memberManager.signUp(identity, "새닉네임", ALL_TERMS))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_CONFLICT);

        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(consentRepository.count()).isZero();
    }

    @Covers({"41:AC-6", "R-MEMBER-2"})
    @Test
    void 다른_회원이_쓰는_닉네임으로_가입하면_가입되고_두_회원의_닉네임이_같다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .nickname("따닥이")
                .create()
        );

        memberManager.signUp(identity("google-subject-2"), "따닥이", ALL_TERMS);

        assertThat(memberRepository.findAll())
            .extracting(member -> member.getNickname().value())
            .containsExactlyInAnyOrder("따닥이", "따닥이");
    }

    @Covers({"41:AC-12", "R-MEMBER-5"})
    @Test
    void 가입하면_약관_동의의_약관_버전이_함께_저장된다() {
        memberManager.signUp(identity("google-subject-1"), "따닥이", ALL_TERMS);

        assertThat(consentRepository.findAll())
            .allSatisfy(
                consent -> assertThat(consent.getTermsVersion())
                    .isEqualTo(consent.getTermsType().currentVersion())
            );
    }

    @Covers({"41:AC-8", "R-MEMBER-4"})
    @Test
    void 필수_약관이_빠지면_거절되고_회원도_저장되지_않는다() {
        var identity = identity("google-subject-1");
        var terms = EnumSet.of(TermsType.AGE_14_OR_OVER, TermsType.TERMS_OF_SERVICE);

        assertThatThrownBy(() -> memberManager.signUp(identity, "따닥이", terms))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);

        assertThat(memberRepository.count()).isZero();
        assertThat(consentRepository.count()).isZero();
    }

    @Covers({"41:AC-7", "R-MEMBER-1"})
    @Test
    void 닉네임이_규칙에_맞지_않으면_거절되고_회원도_약관_동의도_저장되지_않는다() {
        var identity = identity("google-subject-1");

        assertThatThrownBy(() -> memberManager.signUp(identity, "따", ALL_TERMS))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);

        assertThat(memberRepository.count()).isZero();
        assertThat(consentRepository.count()).isZero();
    }

    @Covers({"41:AC-8", "R-MEMBER-4"})
    @Test
    void 이미_회원인_로그인_계정이라도_필수_약관이_빠지면_약관_동의로_거절된다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .nickname("먼저온회원")
                .create()
        );
        var identity = identity("google-subject-1");
        var terms = EnumSet.of(TermsType.AGE_14_OR_OVER, TermsType.TERMS_OF_SERVICE);

        assertThatThrownBy(() -> memberManager.signUp(identity, "새닉네임", terms))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
    }

    @Covers({"75:AC-1", "R-MEMBER-6"})
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void 이메일이_없거나_비어_있는_신원으로_가입하면_거절되고_아무것도_저장되지_않는다(String email) {
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", email);

        assertThatThrownBy(() -> memberManager.signUp(identity, "따닥이", ALL_TERMS))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);

        assertThat(memberRepository.count()).isZero();
        assertThat(consentRepository.count()).isZero();
    }

    @Covers("74:AC-1")
    @Test
    void 닉네임을_바꾸면_저장된_회원의_닉네임이_바뀐다() {
        Member member = memberRepository.save(MemberFixture.member().nickname("따닥이").create());

        memberManager.changeNickname(member.getId(), "새따닥이");

        Member saved = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(saved.getNickname().value()).isEqualTo("새따닥이");
    }

    @Covers({"74:AC-3", "R-MEMBER-2"})
    @Test
    void 다른_회원이_쓰는_닉네임으로_바꾸면_바뀌고_두_회원의_닉네임이_같다() {
        memberRepository.save(MemberFixture.member().subject("google-subject-1").nickname("따닥이").create());
        Member member = memberRepository
            .save(MemberFixture.member().subject("google-subject-2").nickname("새따닥이").create());

        memberManager.changeNickname(member.getId(), "따닥이");

        assertThat(memberRepository.findAll())
            .extracting(saved -> saved.getNickname().value())
            .containsExactlyInAnyOrder("따닥이", "따닥이");
    }

    @Covers({"74:AC-2", "R-MEMBER-1"})
    @Test
    void 규칙을_어긴_닉네임으로_바꾸면_거절되고_저장된_닉네임은_그대로다() {
        Member member = memberRepository.save(MemberFixture.member().nickname("따닥이").create());

        assertThatThrownBy(() -> memberManager.changeNickname(member.getId(), "따"))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);

        Member saved = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(saved.getNickname().value()).isEqualTo("따닥이");
    }

    @Covers("74:AC-5")
    @Test
    void 삭제_상태인_회원의_닉네임을_바꾸면_거절되고_저장된_닉네임은_그대로다() {
        Member member = MemberFixture.member().nickname("따닥이").create();
        member.delete(LocalDateTime.now());
        memberRepository.save(member);

        assertThatThrownBy(() -> memberManager.changeNickname(member.getId(), "새따닥이"))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);

        Member saved = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(saved.getNickname().value()).isEqualTo("따닥이");
    }

    private SocialIdentity identity(String subject) {
        return new SocialIdentity(SocialProvider.GOOGLE, subject, "ttadak@gmail.com");
    }

}
