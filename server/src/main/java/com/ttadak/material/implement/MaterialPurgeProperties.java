package com.ttadak.material.implement;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ttadak.material.purge")
record MaterialPurgeProperties(
    Duration retention
) {

}
