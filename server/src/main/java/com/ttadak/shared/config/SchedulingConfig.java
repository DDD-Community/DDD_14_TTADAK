package com.ttadak.shared.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** {@code @Scheduled} 메서드를 Spring Boot가 만드는 기본 스케줄러에서 실행한다. 테스트 프로필은 속성으로 끈다. */
@ConditionalOnProperty(prefix = "ttadak.scheduling", name = "enabled", matchIfMissing = true)
@Configuration
@EnableScheduling
public class SchedulingConfig {

}
