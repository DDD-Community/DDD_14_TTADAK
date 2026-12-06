package com.ttadak.member.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Consent extends BaseEntity {

    @Column(nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TermsType termsType;

    private LocalDate termsVersion;

    @Column(nullable = false)
    private LocalDateTime agreedAt;

    public static void validateRequired(Set<TermsType> terms) {
        if (!TermsType.isAllRequiredIn(terms)) {
            throw CustomException.validation("consents", "필수 약관에 모두 동의해 주세요.");
        }
    }

    public static List<Consent> agree(Long memberId, Set<TermsType> terms, LocalDateTime now) {
        validateRequired(terms);

        return terms.stream()
            .map(termsType -> agree(memberId, termsType, now))
            .toList();
    }

    private static Consent agree(Long memberId, TermsType termsType, LocalDateTime now) {
        Consent consent = new Consent();

        consent.memberId = requireNonNull(memberId, "memberId");
        consent.termsType = requireNonNull(termsType, "termsType");
        consent.termsVersion = termsType.currentVersion();
        consent.agreedAt = requireNonNull(now, "now");

        return consent;
    }

}
