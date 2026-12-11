package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SentenceTest {

    @Covers("149:AC-3")
    @Test
    void 문장을_만들면_글자_수는_문장의_글의_글자_수다() {
        Sentence sentence = Sentence.confirm(1L, 2, 1, "1771년 J. Priestley가 처음 관찰했다.", List.of());

        assertThat(sentence.getCharacterCount()).isEqualTo(28);
    }

    @Covers({"149:AC-15", "R-SECTION-13"})
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "  "})
    void 문장의_글이_비었거나_공백뿐이면_문장을_만들지_못한다(String text) {
        assertThatThrownBy(() -> Sentence.confirm(1L, 1, 1, text, List.of()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR);
    }

}
