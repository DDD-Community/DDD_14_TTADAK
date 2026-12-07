package com.ttadak.member.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class NicknameTest {

    @Covers({"41:AC-7", "R-MEMBER-1"})
    @ParameterizedTest
    @ValueSource(strings = {"따닥", "따닥이Tta12가나", "Ttadak2025"})
    void 한글_완성형_영문_숫자로_2자에서_10자인_닉네임은_받는다(String value) {
        Nickname nickname = new Nickname(value);

        assertThat(nickname.value()).isEqualTo(value);
    }

    @Covers({"41:AC-7", "74:AC-2", "R-MEMBER-1"})
    @ParameterizedTest
    @ValueSource(strings = {"따", "따닥이따닥이따닥이따닥", "ㄸㄷ", "따닥ㅇ", "따 닥", "따닥!"})
    void 규칙에_맞지_않는_닉네임은_닉네임_필드로_거절된다(String value) {
        assertThatThrownBy(() -> new Nickname(value))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("nickname", "닉네임은 한글, 영문, 숫자로 2~10자까지 쓸 수 있어요.")
                );
            });
    }

}
