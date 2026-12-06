package com.ttadak.member.domain;

import java.time.LocalDate;
import java.util.Collection;
import java.util.EnumSet;

/** 약관 종류. 지금은 모든 종류가 필수 약관이다(ACC-04 회원가입 항목). 약관 버전은 시행일이고, 만 14세 이상 확인에는 없다. */
public enum TermsType {

    AGE_14_OR_OVER(null),
    TERMS_OF_SERVICE(LocalDate.of(2026, 12, 19)),
    PRIVACY_COLLECTION(LocalDate.of(2026, 12, 19))

    ;

    private final LocalDate currentVersion;

    TermsType(LocalDate currentVersion) {
        this.currentVersion = currentVersion;
    }

    public LocalDate currentVersion() {
        return currentVersion;
    }

    public static boolean isAllRequiredIn(Collection<TermsType> agreed) {
        return agreed.containsAll(EnumSet.allOf(TermsType.class));
    }

}
