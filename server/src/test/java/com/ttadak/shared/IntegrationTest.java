package com.ttadak.shared;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

/**
 * 응용 계층 통합 테스트. 응용 계층, 저장소, DB를 실제로 연결하고 Google과 AI는 fake로 바꾼다. {@code @Async} 메서드는 부른 스레드에서 실행한다. 매 테스트
 * 전에 DB를 비운다. 커밋 뒤에 비동기로 받는 리스너는 {@link AsyncIntegrationTest}로 확인한다.
 */
@ActiveProfiles("test")
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@SpringBootTest
@Import({
    PostgresTestConfig.class,
    FakeSocialAuthConfig.class,
    FakeSectionSplitterConfig.class,
    FakeSectionsConfirmedListenerConfig.class,
    FakeSectionsDeletedListenerConfig.class,
    FakeSectionsPurgedListenerConfig.class,
    SyncAsyncConfig.class
})
@ExtendWith(DatabaseCleaner.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public @interface IntegrationTest {

}
