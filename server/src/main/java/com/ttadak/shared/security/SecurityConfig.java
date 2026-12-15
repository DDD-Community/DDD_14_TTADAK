package com.ttadak.shared.security;

import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.logging.TraceIdHeader;
import com.ttadak.shared.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.RequestRejectedHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(CorsProperties.class)
class SecurityConfig {

    /** 인증 없이 부르는 경로. 허용 설정과 액세스 토큰 헤더 읽기가 이 목록 하나를 쓴다. */
    private static final RequestMatcher PUBLIC_PATHS = new OrRequestMatcher(
        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/login"),
        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/reissue"),
        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/health"),
        PathPatternRequestMatcher.withDefaults().matcher("/v3/api-docs"),
        PathPatternRequestMatcher.withDefaults().matcher("/v3/api-docs/**")
    );

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper, JwtDecoder accessTokenDecoder) {
        AuthenticationEntryPoint unauthenticated = unauthenticated(jsonMapper);

        http.cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(
                requests -> requests
                    .requestMatchers(PUBLIC_PATHS)
                    .permitAll()
                    .anyRequest()
                    .authenticated()
            )
            .oauth2ResourceServer(
                resourceServer -> resourceServer.jwt(jwt -> jwt.decoder(accessTokenDecoder))
                    .bearerTokenResolver(skipPublicPaths())
                    .authenticationEntryPoint(unauthenticated)
            )
            .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(unauthenticated));

        return http.build();
    }

    /** 자격 증명(쿠키)은 허용하지 않는다. 리프레시 토큰을 응답 본문으로 내려서 필요 없다. */
    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(properties.allowedOrigins());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        configuration.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));
        configuration.setExposedHeaders(List.of(TraceIdHeader.NAME));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /** 공개 경로는 헤더에 맞지 않는 토큰이 있어도 읽지 않아, 토큰의 확인에 걸리지 않는다. */
    private BearerTokenResolver skipPublicPaths() {
        DefaultBearerTokenResolver resolver = new DefaultBearerTokenResolver();

        return request -> PUBLIC_PATHS.matches(request) ? null : resolver.resolve(request);
    }

    /** 필터 단계의 거절은 전역 예외 처리기에 닿지 않아, 같은 모양의 오류 응답과 로그를 여기서 만든다. */
    private AuthenticationEntryPoint unauthenticated(JsonMapper jsonMapper) {
        return (request, response, ex) -> writeError(jsonMapper, request, response, ErrorCode.DEFAULT_UNAUTHENTICATED);
    }

    /** 방화벽이 URL을 거절한 요청도 같은 모양으로 응답한다. {@code sendError}를 쓰지 않아 서블릿 컨테이너가 인증이 필요한 {@code /error}로 다시 보내지 않는다. */
    @Bean
    RequestRejectedHandler requestRejectedHandler(JsonMapper jsonMapper) {
        return (
            request,
            response,
            ex) -> writeError(jsonMapper, request, response, ErrorCode.DEFAULT_MALFORMED_REQUEST);
    }

    private void writeError(
        JsonMapper jsonMapper,
        HttpServletRequest request,
        HttpServletResponse response,
        ErrorCode errorCode
    ) throws IOException {
        String message = "[SecurityConfig] 예외 응답 - code=%s, method=%s, path=%s"
            .formatted(errorCode.name(), request.getMethod(), request.getRequestURI());
        switch (errorCode.getLogLevel()) {
            case ERROR -> log.error(message);
            case WARN -> log.warn(message);
            default -> log.info(message);
        }
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        jsonMapper.writeValue(response.getOutputStream(), ApiResponse.error(errorCode));
    }

}
