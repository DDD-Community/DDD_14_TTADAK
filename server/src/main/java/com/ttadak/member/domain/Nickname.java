package com.ttadak.member.domain;

import com.ttadak.shared.error.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.regex.Pattern;

@Embeddable
public record Nickname(
    @Column(name = "nickname", nullable = false)
    String value
) {

    private static final Pattern RULE = Pattern.compile("^[가-힣a-zA-Z0-9]{2,10}$");

    public Nickname {
        if (value == null || !RULE.matcher(value).matches()) {
            throw CustomException.validation("nickname", "닉네임은 한글, 영문, 숫자로 2~10자까지 쓸 수 있어요.");
        }
    }

}
