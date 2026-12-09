package com.ttadak.shared.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@ConditionalOnProperty(prefix = "ttadak.scheduling", name = "enabled", matchIfMissing = true)
@Configuration
@EnableScheduling
public class SchedulingConfig {

}
