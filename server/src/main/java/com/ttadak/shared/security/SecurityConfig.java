package com.ttadak.shared.security;

import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper) {
        http.csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(
                requests -> requests
                    .requestMatchers(HttpMethod.POST, "/api/members")
                    .permitAll()
                    .requestMatchers("/v3/api-docs", "/v3/api-docs/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated()
            )
            .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(unauthenticated(jsonMapper)));

        return http.build();
    }

    /** 필터 단계의 거절은 전역 예외 처리기에 닿지 않아, 같은 모양의 오류 응답과 로그를 여기서 만든다. */
    private AuthenticationEntryPoint unauthenticated(JsonMapper jsonMapper) {
        ErrorCode errorCode = ErrorCode.DEFAULT_UNAUTHENTICATED;

        return (request, response, ex) -> {
            log.warn(
                "[SecurityConfig] 예외 응답 - code={}, method={}, path={}",
                errorCode.name(),
                request.getMethod(),
                request.getRequestURI()
            );
            response.setStatus(errorCode.getStatus().value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            jsonMapper.writeValue(response.getOutputStream(), ApiResponse.error(errorCode));
        };
    }

}
