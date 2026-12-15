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

    @Test
    @Covers("213:AC-3")
    void 웹으로_노출하는_actuator_엔드포인트는_헬스_하나이고_운영_설정이_바꾸지_않는다() throws IOException {
        PropertySource<?> common = load("application.yml");
        PropertySource<?> prod = load("application-prod.yml");

        assertThat(common.getProperty("management.endpoints.web.exposure.include")).isEqualTo("health");
        assertThat(prod.getProperty("management.endpoints.web.exposure.include")).isNull();
        assertThat(prod.getProperty("management.endpoints.web.exposure.exclude")).isNull();
    }

    @Test
    @Covers("213:AC-4")
    void 서버는_종료할_때_처리_중인_요청이_끝난_뒤_종료한다() throws IOException {
        PropertySource<?> common = load("application.yml");

        assertThat(common.getProperty("server.shutdown")).isEqualTo("graceful");
    }

    @Test
    @Covers("213:AC-5")
    void 서버는_프록시가_붙인_헤더로_클라이언트_주소와_HTTPS를_읽는다() throws IOException {
        PropertySource<?> common = load("application.yml");

        assertThat(common.getProperty("server.forward-headers-strategy")).isEqualTo("native");
    }

    @Test
    @Covers("245:AC-1")
    void 운영_설정은_확인_수준을_정하지_않으면_인증서를_확인하는_연결로_앱_계정이_DB에_접속한다() throws IOException {
        PropertySource<?> prod = load("application-prod.yml");

        assertThat(prod.getProperty("spring.datasource.url")).isEqualTo(
            "jdbc:postgresql://${DB_HOST}:5432/${DB_NAME}?sslmode=${DB_SSL_MODE:verify-full}&sslrootcert=/app/rds-global-bundle.pem"
        );
        assertThat(prod.getProperty("spring.datasource.username")).isEqualTo("${DB_USERNAME}");
        assertThat(prod.getProperty("spring.datasource.password")).isEqualTo("${DB_PASSWORD}");
    }

    @Test
    @Covers("245:AC-2")
    void 운영_설정의_Flyway는_연결_풀과_같은_주소에_마이그레이션_계정으로_접속한다() throws IOException {
        PropertySource<?> prod = load("application-prod.yml");

        assertThat(prod.getProperty("spring.flyway.user")).isEqualTo("${DB_MIGRATION_USERNAME}");
        assertThat(prod.getProperty("spring.flyway.password")).isEqualTo("${DB_MIGRATION_PASSWORD}");
        assertThat(prod.getProperty("spring.flyway.url")).isNull();
    }

    @Test
    @Covers("268:AC-6")
    void 운영_설정의_Flyway는_이미_적용한_버전보다_이른_마이그레이션도_적용한다() throws IOException {
        PropertySource<?> prod = load("application-prod.yml");

        assertThat(prod.getProperty("spring.flyway.out-of-order")).isEqualTo(true);
    }

    @Test
    @Covers("268:AC-10")
    void 운영_설정의_Flyway는_적용한_마이그레이션이_없는_직전_버전도_거절하지_않는다() throws IOException {
        PropertySource<?> prod = load("application-prod.yml");

        assertThat(prod.getProperty("spring.flyway.ignore-migration-patterns")).isEqualTo("*:future,*:missing");
    }

    private PropertySource<?> load(String fileName) throws IOException {
        List<PropertySource<?>> sources = new YamlPropertySourceLoader()
            .load(fileName, new ClassPathResource(fileName));

        return sources.getFirst();
    }

}
