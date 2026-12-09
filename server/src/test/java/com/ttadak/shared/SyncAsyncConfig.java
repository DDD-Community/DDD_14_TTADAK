package com.ttadak.shared;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SyncTaskExecutor;

/**
 * {@code @Async} 메서드를 부른 스레드에서 실행한다. 테스트가 sleep 없이 뽑기의 결과를 확인한다. 이 빈이 있으면 Spring Boot의 기본 실행기는 만들어지지 않는다.
 */
@TestConfiguration(proxyBeanMethods = false)
public class SyncAsyncConfig {

    @Bean
    SyncTaskExecutor taskExecutor() {
        return new SyncTaskExecutor();
    }

}
