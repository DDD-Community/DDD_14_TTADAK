package com.ttadak.shared.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ttadak.shared.web.AuthMemberArgumentResolver;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

@Configuration
class WebConfig implements WebMvcConfigurer {

    private static final DateTimeFormatter RESPONSE_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss");

    // 우리 컨트롤러에만 붙인다. 라이브러리의 컨트롤러(API 문서)는 경로가 그대로다.
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", HandlerTypePredicate.forBasePackage("com.ttadak"));
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new AuthMemberArgumentResolver());
    }

    /**
     * 응답의 시각은 초까지만 내보낸다. strict가 아니면 Jackson이 요청 시각의 {@code Z}를 시간대 변환 없이 떼고 읽는다.
     * 요청의 enum 필드는 상수의 이름만 받는다. 켜지 않으면 숫자를 순번으로 읽어 상수가 아닌 값을 받는다.
     */
    @Bean
    JsonMapperBuilderCustomizer apiJsonFormat() {
        SimpleModule module = new SimpleModule()
            .addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(RESPONSE_TIME));

        return builder -> builder.addModule(module)
            .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
            .withConfigOverride(
                LocalDateTime.class,
                override -> override.setFormat(JsonFormat.Value.forLeniency(false))
            );
    }

}
