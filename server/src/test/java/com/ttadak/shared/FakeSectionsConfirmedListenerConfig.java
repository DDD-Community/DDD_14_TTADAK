package com.ttadak.shared;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class FakeSectionsConfirmedListenerConfig {

    @Bean
    FakeSectionsConfirmedListener fakeSectionsConfirmedListener() {
        return new FakeSectionsConfirmedListener();
    }

}
