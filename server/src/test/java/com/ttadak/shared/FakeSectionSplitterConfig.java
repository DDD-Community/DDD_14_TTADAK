package com.ttadak.shared;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** 테스트 프로필은 가짜 AI의 빈을 끄고(application-test.yml) 이 fake를 등록한다. */
@TestConfiguration(proxyBeanMethods = false)
public class FakeSectionSplitterConfig {

    @Bean
    FakeSectionSplitter fakeSectionSplitter() {
        return new FakeSectionSplitter();
    }

}
