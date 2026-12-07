package com.ttadak.shared;

import com.ttadak.auth.implement.SocialAuthClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** 테스트 프로필은 Google의 구현 빈을 끄고(application-test.yml) 이 fake를 등록한다. */
@TestConfiguration(proxyBeanMethods = false)
public class FakeSocialAuthConfig {

    @Bean
    SocialAuthClient fakeSocialAuthClient() {
        return new FakeSocialAuthClient();
    }

}
