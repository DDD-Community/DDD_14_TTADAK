package com.ttadak.shared.error;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.ttadak.material.implement.MaterialFile;
import com.ttadak.shared.Covers;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.LoggerFactory;

class AsyncExceptionHandlerTest {

    private final AsyncExceptionHandler asyncExceptionHandler = new AsyncExceptionHandler();
    private final Logger handlerLogger = (Logger) LoggerFactory.getLogger(AsyncExceptionHandler.class);
    private final ListAppender<ILoggingEvent> handlerLogs = new ListAppender<>();

    @BeforeEach
    void captureHandlerLogs() {
        handlerLogs.start();
        handlerLogger.addAppender(handlerLogs);
    }

    @AfterEach
    void releaseHandlerLogs() {
        handlerLogger.detachAppender(handlerLogs);
    }

    @Covers("123:AC-1")
    @ParameterizedTest
    @CsvSource({"DEFAULT_INTERNAL_ERROR, ERROR", "DEFAULT_FORBIDDEN, WARN", "DEFAULT_NOT_FOUND, INFO"})
    void 비동기_작업의_공통_예외는_오류_코드의_로그_수준으로_메서드와_인자와_함께_한_번_남는다(ErrorCode errorCode, String level)
        throws NoSuchMethodException {
        Method method = AsyncWork.class.getDeclaredMethod("run", Long.class);
        var exception = new CustomException(errorCode, "자료 본문 없음 - materialId=3");

        asyncExceptionHandler.handleUncaughtException(exception, method, 3L);

        assertThat(handlerLogs.list).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.toLevel(level));
            assertThat(event.getFormattedMessage()).contains(
                "code=" + errorCode.name(),
                "message=자료 본문 없음 - materialId=3",
                "method=AsyncWork.run",
                "params=[3]"
            );
            assertThat(event.getThrowableProxy().getClassName()).isEqualTo(CustomException.class.getName());
        });
    }

    @Covers("123:AC-2")
    @Test
    void 비동기_작업의_처리하지_못한_예외는_원인과_메서드와_인자와_함께_오류_수준으로_한_번_남는다() throws NoSuchMethodException {
        Method method = AsyncWork.class.getDeclaredMethod("run", Long.class);
        var exception = new IllegalStateException("예상하지 못한 실패");

        asyncExceptionHandler.handleUncaughtException(exception, method, 3L);

        assertThat(handlerLogs.list).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.ERROR);
            assertThat(event.getFormattedMessage()).contains("method=AsyncWork.run", "params=[3]");
            assertThat(event.getThrowableProxy().getClassName()).isEqualTo(IllegalStateException.class.getName());
            assertThat(event.getThrowableProxy().getMessage()).isEqualTo("예상하지 못한 실패");
        });
    }

    @Covers("208:AC-10")
    @Test
    void 비동기_작업이_올린_파일을_인자로_받아_예외가_빠져나오면_로그에_파일_이름이_없다() throws NoSuchMethodException {
        Method method = AsyncWork.class.getDeclaredMethod("extract", MaterialFile.class);
        byte[] content = "가".getBytes();
        var file = new MaterialFile("개인정보.docx", content, content.length);

        asyncExceptionHandler.handleUncaughtException(new IllegalStateException("추출 실패"), method, file);

        assertThat(handlerLogs.list).singleElement()
            .satisfies(
                event -> assertThat(event.getFormattedMessage()).contains("method=AsyncWork.extract")
                    .doesNotContain("개인정보")
            );
    }

    static class AsyncWork {

        void run(Long materialId) {
        }

        void extract(MaterialFile file) {
        }

    }

}
