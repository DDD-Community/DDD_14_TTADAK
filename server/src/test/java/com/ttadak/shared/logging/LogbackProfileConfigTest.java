package com.ttadak.shared.logging;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import com.ttadak.shared.Covers;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Consumer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ansi.AnsiOutput;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** 프로필의 로그 설정 파일을 새 로거 컨텍스트에 읽는다. 테스트 JVM의 로그 시스템은 바꾸지 않는다. */
class LogbackProfileConfigTest {

    private static final String TRACE_ID = "3f9a1c0b2d4e5f60";

    private AnsiOutput.Enabled originalAnsi;

    @BeforeEach
    void rememberAnsi() {
        originalAnsi = AnsiOutput.getEnabled();
    }

    @AfterEach
    void restoreAnsi() {
        AnsiOutput.setEnabled(originalAnsi);
    }

    @Covers("208:AC-1")
    @Test
    void 운영_설정_파일의_루트_로그_수준은_INFO다() {
        readLogback("logback-prod.xml", context -> {
            assertThat(context.getLogger(Logger.ROOT_LOGGER_NAME).getLevel()).isEqualTo(Level.INFO);
        });
    }

    @Covers("208:AC-14")
    @Test
    void 운영_설정_파일은_Spring의_시작_로그를_줄이려고_org_springframework를_WARN으로_둔다() {
        readLogback("logback-prod.xml", context -> {
            assertThat(context.getLogger("org.springframework").getLevel()).isEqualTo(Level.WARN);
        });
    }

    @Covers("208:AC-15")
    @Test
    void 운영_설정_파일은_루트를_올려도_우리_코드의_로그가_남게_com_ttadak를_INFO로_둔다() {
        readLogback("logback-prod.xml", context -> {
            assertThat(context.getLogger("com.ttadak").getLevel()).isEqualTo(Level.INFO);
        });
    }

    @Covers("208:AC-2")
    @Test
    void 운영_설정_파일로_낸_로그_줄에는_색_코드가_없고_콘솔_문자_집합은_UTF_8이다() {
        AnsiOutput.setEnabled(AnsiOutput.Enabled.ALWAYS);

        readLogback("logback-prod.xml", context -> {
            String line = encode(context, Map.of("traceId", TRACE_ID));

            assertThat(line).doesNotContain("\u001B");
            assertThat(consoleEncoder(context).getCharset()).isEqualTo(StandardCharsets.UTF_8);
        });
    }

    @Covers("208:AC-3")
    @Test
    void 운영과_local_설정_파일은_같은_이벤트로_같은_줄을_낸다() {
        AnsiOutput.setEnabled(AnsiOutput.Enabled.NEVER);
        String[] localLine = new String[1];
        readLogback("logback-local.xml", context -> localLine[0] = encode(context, Map.of("traceId", TRACE_ID)));

        readLogback("logback-prod.xml", context -> {
            String prodLine = encode(context, Map.of("traceId", TRACE_ID));

            assertThat(prodLine).isEqualTo(localLine[0]);
            assertThat(prodLine).matches(
                "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} \\[ INFO] \\[" + TRACE_ID
                    + "] \\[main] .{40} - 요청을 처리했다"
            );
        });
    }

    @Covers("208:AC-3")
    @Test
    void 요청_밖에서_낸_이벤트는_요청_식별자_자리에_SYSTEM이_나온다() {
        readLogback("logback-prod.xml", context -> {
            String line = encode(context, Map.of());

            assertThat(line).contains(" [SYSTEM] [main] ");
        });
    }

    @Covers("208:AC-4")
    @Test
    void local_설정_파일은_개발_수준의_로그를_내고_색_코드를_쓴다() {
        AnsiOutput.setEnabled(AnsiOutput.Enabled.ALWAYS);

        readLogback("logback-local.xml", context -> {
            assertThat(context.getLogger("com.ttadak").getLevel()).isEqualTo(Level.DEBUG);
            assertThat(context.getLogger("org.hibernate.SQL").getLevel()).isEqualTo(Level.DEBUG);
            assertThat(context.getLogger("org.hibernate.orm.jdbc.bind").getLevel()).isEqualTo(Level.TRACE);
            assertThat(encode(context, Map.of("traceId", TRACE_ID))).contains("\u001B");
        });
    }

    @Covers("208:AC-13")
    @Test
    void 각_프로필의_설정은_그_프로필의_로그_설정_파일을_가리킨다() {
        assertThat(loggingConfigOf("local")).isEqualTo("classpath:logback-local.xml");
        assertThat(loggingConfigOf("prod")).isEqualTo("classpath:logback-prod.xml");
    }

    private String loggingConfigOf(String profile) {
        String[] loggingConfig = new String[1];
        new ApplicationContextRunner().withInitializer(new ConfigDataApplicationContextInitializer())
            .withPropertyValues("spring.profiles.active=" + profile)
            .run(context -> loggingConfig[0] = context.getEnvironment().getProperty("logging.config"));

        return loggingConfig[0];
    }

    private void readLogback(String resource, Consumer<LoggerContext> assertion) {
        LoggerContext context = new LoggerContext();
        try {
            JoranConfigurator configurator = new JoranConfigurator();
            configurator.setContext(context);
            configurator.doConfigure(getClass().getResource("/" + resource));
            assertion.accept(context);
        } catch (JoranException e) {
            throw new IllegalStateException("로그 설정 파일을 읽지 못했다 - resource=" + resource, e);
        } finally {
            context.stop();
        }
    }

    private String encode(LoggerContext context, Map<String, String> mdc) {
        Logger logger = context.getLogger("com.ttadak.shared.logging.RequestLogFilter");
        LoggingEvent event = new LoggingEvent(Logger.class.getName(), logger, Level.INFO, "요청을 처리했다", null, null);
        event.setThreadName("main");
        event.setTimeStamp(0L);
        event.setMDCPropertyMap(mdc);
        byte[] bytes = consoleEncoder(context).encode(event);

        return new String(bytes, StandardCharsets.UTF_8).stripTrailing();
    }

    @SuppressWarnings("unchecked")
    private PatternLayoutEncoder consoleEncoder(LoggerContext context) {
        ConsoleAppender<?> appender = (ConsoleAppender<?>) context.getLogger(Logger.ROOT_LOGGER_NAME)
            .getAppender("CONSOLE");

        return (PatternLayoutEncoder) appender.getEncoder();
    }

}
