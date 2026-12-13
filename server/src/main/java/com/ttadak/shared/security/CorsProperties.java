package com.ttadak.shared.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("ttadak.cors")
public record CorsProperties(
    @DefaultValue
    List<String> allowedOrigins
) {

}
