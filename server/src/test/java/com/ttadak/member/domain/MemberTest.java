package com.ttadak.member.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.shared.Covers;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class MemberTest {

    @Covers({"75:AC-2", "R-MEMBER-6"})
    @Test
    void 이메일이_있으면_회원이_만들어지고_이메일이_남는다() {
        Member member = MemberFixture.member()
            .email("ttadak@gmail.com")
            .create();

        assertThat(member.getEmail()).isEqualTo("ttadak@gmail.com");
    }

    @Covers({"75:AC-2", "R-MEMBER-6"})
    @ParameterizedTest
    @MethodSource("이메일이_없거나_비어_있는_경우")
    void 이메일이_없거나_비어_있으면_회원을_만들지_못한다(String email, Class<? extends RuntimeException> expected) {
        MemberFixture fixture = MemberFixture.member()
            .email(email);

        assertThatThrownBy(fixture::create)
            .isInstanceOf(expected);
    }

    static Stream<Arguments> 이메일이_없거나_비어_있는_경우() {
        return Stream.of(
            Arguments.of(null, NullPointerException.class),
            Arguments.of("", IllegalArgumentException.class),
            Arguments.of(" ", IllegalArgumentException.class),
            Arguments.of("\t", IllegalArgumentException.class)
        );
    }

    @Covers("74:AC-1")
    @Test
    void 닉네임을_바꾸면_회원의_닉네임이_받은_닉네임이_된다() {
        Member member = MemberFixture.member().nickname("따닥이").create();

        member.changeNickname(new Nickname("새따닥이"));

        assertThat(member.getNickname()).isEqualTo(new Nickname("새따닥이"));
    }

}
