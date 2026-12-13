package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.shared.Covers;
import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.LoggerFactory;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.transaction.CannotCreateTransactionException;

class LastStudiedAtRecorderTest {

    private static final Long MATERIAL_ID = 3L;
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 10, 0);

    private final MaterialManager materialManager = mock(MaterialManager.class);
    private final LastStudiedAtRecorder lastStudiedAtRecorder = new LastStudiedAtRecorder(materialManager);
    private final Logger recorderLogger = (Logger) LoggerFactory.getLogger(LastStudiedAtRecorder.class);
    private final ListAppender<ILoggingEvent> recorderLogs = new ListAppender<>();

    @BeforeEach
    void captureRecorderLogs() {
        recorderLogs.start();
        recorderLogger.addAppender(recorderLogs);
    }

    @AfterEach
    void releaseRecorderLogs() {
        recorderLogger.detachAppender(recorderLogs);
    }

    static Stream<RuntimeException> databaseFailures() {
        return Stream.of(
            new QueryTimeoutException("DB 오류"),
            new CannotCreateTransactionException("커넥션을 얻지 못함")
        );
    }

    @Covers("164:AC-11")
    @ParameterizedTest
    @MethodSource("databaseFailures")
    void 최근_학습_시각을_바꾸다_DB_오류가_나면_실패를_넘기지_않고_경고로_남긴다(RuntimeException failure) {
        doThrow(failure).when(materialManager).recordStudied(MATERIAL_ID, NOW);

        assertThatCode(() -> lastStudiedAtRecorder.record(MATERIAL_ID, NOW)).doesNotThrowAnyException();

        assertThat(recorderLogs.list).singleElement()
            .satisfies(event -> {
                assertThat(event.getLevel()).isEqualTo(Level.WARN);
                assertThat(event.getFormattedMessage())
                    .isEqualTo("[LastStudiedAtRecorder] 최근 학습 시각 갱신 실패 - materialId=3, now=2026-12-12T10:00");
            });
    }

}
