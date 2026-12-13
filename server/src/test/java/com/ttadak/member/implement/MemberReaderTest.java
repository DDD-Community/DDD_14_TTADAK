package com.ttadak.member.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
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

    @Covers("73:AC-1")
    @Test
    void 회원_id로_찾으면_그_회원을_돌려준다() {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-other")
                .create()
        );
        Member registered = memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .create()
        );

        Member found = memberReader.find(registered.getId());

        assertThat(found.getId()).isEqualTo(registered.getId());
        assertThat(found.getSocialAccount()).isEqualTo(new SocialAccount(SocialProvider.GOOGLE, "google-subject-1"));
    }

    @Covers("73:AC-4")
    @Test
    void 삭제_상태인_회원의_id로_찾으면_회원이_없는_것으로_거절된다() {
        Member deleted = MemberFixture.member().create();
        deleted.delete(LocalDateTime.of(2026, 12, 7, 10, 0));
        memberRepository.save(deleted);

        assertThatThrownBy(() -> memberReader.find(deleted.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
    }

}
