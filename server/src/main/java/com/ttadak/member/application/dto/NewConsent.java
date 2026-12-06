package com.ttadak.member.application.dto;

import com.ttadak.member.domain.TermsType;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record NewConsent(
    Set<TermsType> terms
) {

    public static NewConsent from(Set<TermsType> terms) {
        return NewConsent.builder()
            .terms(Set.copyOf(terms))
            .build();
    }

}
