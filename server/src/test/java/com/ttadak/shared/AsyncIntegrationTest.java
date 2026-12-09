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
 * 비동기 통합 테스트. {@link IntegrationTest}와 같지만 {@code @Async} 메서드를 {@code AsyncConfig}의 Executor(다른 스레드)에서 실행한다. 커밋 뒤에 비동기로
 * 받는 리스너처럼 트랜잭션과 스레드가 운영과 같아야 하는 테스트에 쓰고, 결과는 Awaitility로 기다린다.
 */
@ActiveProfiles("test")
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@SpringBootTest
@Import({PostgresTestConfig.class, FakeSocialAuthConfig.class, FakeSectionSplitterConfig.class})
@ExtendWith(DatabaseCleaner.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public @interface AsyncIntegrationTest {

}
