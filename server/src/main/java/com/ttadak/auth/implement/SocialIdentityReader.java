package com.ttadak.auth.implement;

import com.ttadak.member.domain.SocialProvider;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class SocialIdentityReader {

    private final Map<SocialProvider, SocialAuthClient> clients;

    /** 로그인 종류 하나에 구현이 둘이면 시작하지 못한다. */
    public SocialIdentityReader(List<SocialAuthClient> clients) {
        this.clients = clients.stream()
            .collect(Collectors.toUnmodifiableMap(SocialAuthClient::provider, Function.identity()));
    }

    public SocialIdentity find(SocialProvider provider, String token) {
        SocialAuthClient client = clients.get(provider);
        if (client == null) {
            throw new IllegalStateException("로그인 종류의 구현이 없습니다: " + provider);
        }

        return client.verify(token);
    }

}
