package com.ttadak.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** {@code @Async} 메서드는 Spring Boot가 만드는 기본 실행기(applicationTaskExecutor)에서 실행한다. */
@Configuration
@EnableAsync
public class AsyncConfig {

}
