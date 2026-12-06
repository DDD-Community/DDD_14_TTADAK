package com.ttadak.member.domain;

import static java.util.Objects.requireNonNull;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record SocialAccount(
    @Enumerated(EnumType.STRING)
    @Column(name = "social_provider", nullable = false)
    SocialProvider provider,

    @Column(name = "social_id", nullable = false)
    String subject
) {

    public SocialAccount {
        requireNonNull(provider, "provider");
        requireNonNull(subject, "subject");
    }

}
