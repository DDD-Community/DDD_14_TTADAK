package com.ttadak.member.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.member.domain.Member;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

@RequiredArgsConstructor
@IntegrationTest
class MemberRepositoryTest {

    private final MemberRepository memberRepository;

    @Covers("R-MEMBER-3")
    @Test
    void 같은_로그인_계정의_회원은_DB가_두_번_저장하지_않는다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .nickname("따닥이")
                .create()
        );
        var sameAccount = MemberFixture.member()
            .subject("google-subject-1")
            .nickname("다른닉네임")
            .create();

        assertThatThrownBy(() -> memberRepository.save(sameAccount))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Covers({"75:AC-2", "R-MEMBER-6"})
    @Test
    void 이메일이_없는_회원은_DB가_저장하지_않는다() {
        Member withoutEmail = newMemberWithoutEmail();

        assertThatThrownBy(() -> memberRepository.saveAndFlush(withoutEmail))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Member newMemberWithoutEmail() {
        Member member = MemberFixture.member().create();
        ReflectionTestUtils.setField(member, "email", null);
        return member;
    }

}
