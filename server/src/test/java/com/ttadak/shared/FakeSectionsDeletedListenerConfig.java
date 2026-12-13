package com.ttadak.shared;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class FakeSectionsDeletedListenerConfig {

    @Bean
    FakeSectionsDeletedListener fakeSectionsDeletedListener() {
        return new FakeSectionsDeletedListener();
    }

}
