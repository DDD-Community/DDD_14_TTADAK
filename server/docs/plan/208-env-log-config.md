# Plan: 환경별 로그 설정 추가

- 상태: 승인
- spec: `docs/spec/208-env-log-config.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `logback-local.xml`, `logback-prod.xml`을 만들고, `application-local.yml`, `application-prod.yml`, `application-test.yml`의 `logging.config`로 연결한다. `application.yml`의 `logging.pattern`과 `application-local.yml`의 `logging.level`은 지운다 | 설정 테스트 `LogbackProfileConfigTest`(DB 없음). 프로필의 xml을 새 `LoggerContext`에 `JoranConfigurator`로 읽어, prod의 루트 로그 수준이 INFO이고(AC-1), 로그 이벤트를 인코딩한 줄에 색 코드가 없고 콘솔 인코더의 문자 집합이 UTF-8이고(AC-2), prod와 local이 같은 이벤트에서 같은 줄을 만들고 줄이 날짜, 수준, `traceId`와 `SYSTEM`, 스레드, 로거, 메시지의 순서다(AC-3). local의 `com.ttadak`와 `org.hibernate.SQL`이 DEBUG이고 `org.hibernate.orm.jdbc.bind`가 TRACE이고 패턴이 `%clr`를 쓴다(AC-4). prod의 `org.springframework`가 WARN이고(AC-14), `com.ttadak`가 INFO다(AC-15). 같은 테스트 클래스가 `ApplicationContextRunner`로 local과 prod의 `logging.config`를 읽어 프로필의 xml을 가리키는지 본다(AC-13) |
| 2 | 오류 코드의 상태와 로그 수준 | 단위 테스트 `ErrorCodeTest`. 모든 `ErrorCode`에서 상태가 5xx이면 로그 수준이 ERROR이고, 4xx이면 ERROR가 아니다(AC-5). 매개변수화 테스트다 |
| 3 | `SecurityConfig`의 CORS 설정에 노출 헤더 `X-Trace-Id` 더하기 | 표현 계층 테스트 `CorsConfigTest`에 더한다. 허용한 출처의 본 요청 응답과 인증 거절 401 응답에 `Access-Control-Expose-Headers`가 `X-Trace-Id`다(AC-6, AC-7) |
| 4 | E2E 시나리오에 로그 확인 더하기 | `MaterialJourneyScenarioTest`의 여정이 끝난 뒤, 캡처한 출력에 올린 글의 문장이 없다(AC-8). `LoginScenarioTest`의 로그 확인에 JWT 비밀 값이 없다는 확인을 더한다(AC-9) |
| 5 | `MaterialFile`의 문자열 표현과 `format()` 메시지에서 파일 이름 빼기 | 단위 테스트. `AsyncExceptionHandlerTest`에 `MaterialFile`을 인자로 둔 사례를 더해 로그에 파일 이름이 없다(AC-10). `MaterialFile`의 단위 테스트로 형식을 모르는 파일의 예외 메시지에 파일 이름이 없다(AC-11) |
| 6 | `docs/architecture.md`의 "배포" | 문서로 확인한다(AC-12). 승인 ①의 문서 커밋에 넣는다 |

- 작업 4의 확인은 E2E의 "비밀 값이 로그에 없는 것"이다(`.claude/rules/testing.md`의 "테스트의 역할"). 새 시나리오를 만들지 않고 있는 여정에 더한다.
- 작업 1의 xml 확인은 로그 시스템 전체를 바꾸지 않고 새 `LoggerContext` 하나에만 읽는다. 테스트가 끝나면 컨텍스트를 멈춘다. 색은 `AnsiOutput`을 끄고 확인하고, 테스트 뒤에 원래 값으로 돌려놓는다.
- 작업 1의 `logging.config` 확인은 prod 프로필이 DB와 비밀 값을 환경 변수로 받아, 컨텍스트를 띄우지 않고 환경의 속성만 읽는다.

## 구조
서비스와 DTO가 없다. 트랜잭션을 열지 않는다.

- `logback-local.xml`: RandSome-back의 `logback-local.xml`처럼 Spring Boot의 `defaults.xml`을 `include`하고, `CONSOLE` 콘솔 appender 하나와 루트 INFO를 둔다. 패턴은 `%clr(%d{yyyy-MM-dd HH:mm:ss.SSS}){faint} %clr([%5p]) %clr([%X{traceId:-SYSTEM}]){magenta} %clr([%thread]){blue} %clr(%-40.40logger{39}){cyan} %clr(-){faint} %m%n%wEx`다. `com.ttadak`와 `org.hibernate.SQL`은 DEBUG, `org.hibernate.orm.jdbc.bind`는 TRACE다.
- `logback-prod.xml`: 같은 `include`와 appender다. 패턴은 local과 같은 줄을 만들되 `%clr`를 쓰지 않는다. 인코더의 문자 집합은 UTF-8이고 루트는 INFO다. `org.springframework`는 WARN, `com.ttadak`는 INFO다. Sentry와 그 밖의 패키지별 로그 수준은 두지 않는다.
- `application-local.yml`, `application-prod.yml`, `application-test.yml`: `logging.config`를 둔다. local은 `classpath:logback-local.xml`, prod는 `classpath:logback-prod.xml`, test는 `classpath:logback-local.xml`이다. `application-test.yml`의 `logging.level`(INFO로 고정)은 그대로 둬서 xml의 DEBUG와 TRACE를 덮는다.
- `application.yml`의 `logging.pattern.correlation`과 `application-local.yml`의 `logging.level`, `application-prod.yml`의 `spring.output.ansi`, `logging`을 지운다.
- 기존 테스트(`FilterOrderTest` 등)가 로그 줄의 `[traceId]`를 확인해, test 프로필에서도 `logback-local.xml`의 패턴이 그 줄을 지킨다.
- `shared.logging.TraceIdHeader`: 헤더 이름 `X-Trace-Id`를 상수로 가진 공개 클래스다. `MdcFilter`의 비공개 상수를 여기로 옮겨 `MdcFilter`와 `SecurityConfig`가 같은 값을 쓴다.
- `SecurityConfig.corsConfigurationSource`: `setExposedHeaders(List.of(TraceIdHeader.NAME))` 한 줄을 더한다.
- `MaterialFile`: `toString()`을 크기만 남기게 재정의하고, `format()`의 버그 메시지에서 파일 이름을 뺀다. `AsyncExceptionHandler`는 바꾸지 않는다.
