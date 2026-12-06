package com.ttadak.member.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ConsentTest {

    private static final LocalDateTime AGREED_AT = LocalDateTime.of(2026, 12, 5, 10, 0);

    @Covers({"41:AC-1", "R-MEMBER-4"})
    @Test
    void 필수_약관_3개에_동의하면_약관마다_동의가_남는다() {
        List<Consent> consents = Consent.agree(1L, EnumSet.allOf(TermsType.class), AGREED_AT);

        assertThat(consents).extracting(Consent::getTermsType)
            .containsExactlyInAnyOrder(
                TermsType.AGE_14_OR_OVER,
                TermsType.TERMS_OF_SERVICE,
                TermsType.PRIVACY_COLLECTION
            );
        assertThat(consents).allSatisfy(consent -> {
            assertThat(consent.getMemberId()).isEqualTo(1L);
            assertThat(consent.getAgreedAt()).isEqualTo(AGREED_AT);
        });
    }

    @Covers({"41:AC-12", "R-MEMBER-5"})
    @Test
    void 이용약관과_개인정보_동의에는_약관_버전이_남고_만_14세_이상_동의에는_남지_않는다() {
        List<Consent> consents = Consent.agree(1L, EnumSet.allOf(TermsType.class), AGREED_AT);

        assertThat(consents)
            .filteredOn(consent -> consent.getTermsType() == TermsType.AGE_14_OR_OVER)
            .singleElement()
            .satisfies(consent -> assertThat(consent.getTermsVersion()).isNull());
        assertThat(consents)
            .filteredOn(consent -> consent.getTermsType() != TermsType.AGE_14_OR_OVER)
            .hasSize(2)
            .allSatisfy(consent -> assertThat(consent.getTermsVersion()).isNotNull());
    }

    @Covers({"41:AC-8", "R-MEMBER-4"})
    @ParameterizedTest
    @EnumSource(TermsType.class)
    void 필수_약관_하나라도_빠지면_약관_동의_필드로_거절된다(TermsType missing) {
        Set<TermsType> terms = EnumSet.complementOf(EnumSet.of(missing));

        assertThatThrownBy(() -> Consent.agree(1L, terms, AGREED_AT))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("consents", "필수 약관에 모두 동의해 주세요.")
                );
            });
    }

}
