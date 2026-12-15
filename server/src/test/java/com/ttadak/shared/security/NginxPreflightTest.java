package com.ttadak.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

class NginxPreflightTest {

    private static final Path NGINX_CONFIG = Path.of("infra/nginx/conf.d/default.conf");

    @Covers("262:AC-16")
    @Test
    void 앱이_멈춘_동안_Nginx가_사전_요청에_허용하는_메서드와_헤더는_앱이_허용하는_것과_같다() throws IOException {
        CorsConfigurationSource source = new SecurityConfig().corsConfigurationSource(new CorsProperties(List.of()));
        CorsConfiguration app = source.getCorsConfiguration(new MockHttpServletRequest("OPTIONS", "/api/materials"));

        List<String> nginxMethods = nginxHeaderValues("Access-Control-Allow-Methods");
        List<String> nginxHeaders = nginxHeaderValues("Access-Control-Allow-Headers");

        assertThat(nginxMethods).containsExactlyInAnyOrderElementsOf(app.getAllowedMethods());
        assertThat(nginxHeaders).containsExactlyInAnyOrderElementsOf(app.getAllowedHeaders());
    }

    private List<String> nginxHeaderValues(String name) throws IOException {
        String config = Files.readString(NGINX_CONFIG);
        Matcher header = Pattern.compile("add_header " + name + " \"(.+)\" always;").matcher(config);
        assertThat(header.find()).isTrue();

        return List.of(header.group(1).split(", "));
    }

}
