package com.ttadak.member.presentation.dto;

import com.ttadak.member.domain.TermsType;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Collection;

/** 동의한 약관 종류에 필수 약관이 모두 있다. 기준은 도메인({@link TermsType#isAllRequiredIn})과 같다. */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = RequiredTermsAgreed.Validator.class)
public @interface RequiredTermsAgreed {

    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<RequiredTermsAgreed, Collection<TermsType>> {

        /** 값이 없는 경우는 {@code @NotNull}이 맡는다. */
        @Override
        public boolean isValid(Collection<TermsType> agreed, ConstraintValidatorContext context) {
            return agreed == null || TermsType.isAllRequiredIn(agreed);
        }

    }

}
