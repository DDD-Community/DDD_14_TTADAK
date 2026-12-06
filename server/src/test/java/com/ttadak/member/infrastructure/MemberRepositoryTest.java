package com.ttadak.member.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

@RequiredArgsConstructor
@IntegrationTest
class MemberRepositoryTest {

    private final MemberRepository memberRepository;

    @Covers("R-MEMBER-2")
    @Test
    void 같은_닉네임의_회원은_DB가_두_번_저장하지_않는다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .nickname("따닥이")
                .create()
        );
        var sameNickname = MemberFixture.member()
            .subject("google-subject-2")
            .nickname("따닥이")
            .create();

        assertThatThrownBy(() -> memberRepository.save(sameNickname))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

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

}
