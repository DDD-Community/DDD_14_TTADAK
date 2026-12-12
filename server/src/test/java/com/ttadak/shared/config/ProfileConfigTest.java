package com.ttadak.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

class ProfileConfigTest {

    @Test
    @Covers("209:AC-1")
    void 공통_설정은_프로필의_기본값을_두지_않는다() throws IOException {
        PropertySource<?> common = load("application.yml");

        assertThat(common.getProperty("spring.profiles.active")).isNull();
    }

    @Test
    @Covers("209:AC-1")
    void 공통_설정의_JWT_비밀_값은_기본값_없이_환경_변수로만_받는다() throws IOException {
        PropertySource<?> common = load("application.yml");

        assertThat(common.getProperty("ttadak.auth.jwt.secret")).isEqualTo("${JWT_SECRET}");
    }

    @Test
    @Covers("209:AC-2")
    void 운영_설정은_API_문서를_끈다() throws IOException {
        PropertySource<?> prod = load("application-prod.yml");

        assertThat(prod.getProperty("springdoc.api-docs.enabled")).isEqualTo(false);
    }

    private PropertySource<?> load(String fileName) throws IOException {
        List<PropertySource<?>> sources = new YamlPropertySourceLoader()
            .load(fileName, new ClassPathResource(fileName));

        return sources.getFirst();
    }

}
