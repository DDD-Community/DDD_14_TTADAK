package com.ttadak.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** {@code @Scheduled} 메서드를 Spring Boot가 만드는 기본 스케줄러에서 실행한다. */
@Configuration
@EnableScheduling
public class SchedulingConfig {

}
