package com.ttadak.member.domain;

import java.util.Collection;
import java.util.EnumSet;

/** 약관 종류. 지금은 모든 종류가 필수 약관이다(ACC-04 회원가입 항목). */
public enum TermsType {

    AGE_14_OR_OVER,
    TERMS_OF_SERVICE,
    PRIVACY_COLLECTION

    ;

    public static boolean isAllRequiredIn(Collection<TermsType> agreed) {
        return agreed.containsAll(EnumSet.allOf(TermsType.class));
    }

}
