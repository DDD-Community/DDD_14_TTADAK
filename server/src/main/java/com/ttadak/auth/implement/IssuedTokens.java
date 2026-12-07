package com.ttadak.auth.implement;

public record IssuedTokens(
    String accessToken,
    String refreshToken
) {

}
