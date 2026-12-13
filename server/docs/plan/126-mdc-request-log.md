# Plan: 요청 식별자(MDC)와 요청 로그 추가

- 상태: 승인
- spec: `docs/spec/126-mdc-request-log.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `MdcFilter`와 `application.yml`의 로그 패턴 | 표현 계층 테스트(임시 컨트롤러). 응답의 `X-Trace-Id`가 16진수 16자이고 두 요청의 값이 다르다(AC-1). 컨트롤러가 남긴 로그 줄(콘솔 출력)에 헤더와 같은 값이 있다(AC-2). 요청 뒤 테스트 스레드의 MDC에 `traceId`가 없다(AC-4). 요청 밖에서 남긴 로그 줄에 `[SYSTEM]`이 있다(AC-7). 실제 서버 테스트(`FilterOrderTest`). 인증이 없는 요청의 401 응답에 헤더가 있고 거절 로그 줄에 같은 값이 있다(AC-3) |
| 2 | `RequestLogFilter` | 표현 계층 테스트(임시 컨트롤러). 성공한 요청이 INFO 수준의 `[HTTP] GET 경로 → 200 (숫자ms)` 한 줄을 남긴다(AC-8). 쿼리 문자열의 값이 요청 로그에 없다(AC-9). 컨트롤러가 예외를 던진 요청의 요청 로그에 500이 있다(AC-10). `/v3/api-docs`와 `/v3/api-docs/swagger-config`의 요청은 요청 로그를 남기지 않는다(AC-11). 실제 서버 테스트(`FilterOrderTest`). 인증이 없는 요청의 요청 로그에 401과 응답 헤더와 같은 `traceId`가 있다(AC-10, AC-2) |
| 3 | `MdcTaskDecorator` | 단위 테스트. 꾸민 작업을 다른 스레드에서 실행하면 꾸민 스레드의 `traceId`를 본다. 작업 전에 MDC가 비어 있던 스레드는 작업 뒤에 빈다. 작업 전에 MDC에 값이 있던 스레드는 작업 뒤에 그 값이 남는다(AC-6) |
| 4 | `AsyncConfig`의 Executor에 `MdcTaskDecorator` 붙이기 | 설정 테스트(DB 없음, `ApplicationContextRunner`). `AsyncConfig`와 `@Async` 메서드를 가진 임시 빈으로 띄운 컨텍스트에서, MDC에 `traceId`를 넣은 스레드가 `@Async` 메서드를 부르면 그 메서드가 같은 `traceId`를 본다(AC-5). 기다림은 `CompletableFuture`의 결과로 한다 |
| 5 | `conventions.md`의 "로그 형식", ADR-0007 | 문서로 확인한다(AC-12, AC-13). 승인 ①의 문서 커밋에 넣는다 |

- 4번 테스트는 `AsyncConfig`의 Executor에서 MDC를 넘기는 설정이 빠지면 실패한다.
- 인증의 필터 단계가 거절하는 요청(AC-3, AC-10의 401)은 실제 서버 테스트 `FilterOrderTest`가 확인한다. 표현 계층 테스트의 MockMvc는 인증의 필터 체인을 다른 필터 뒤에 두어, 두 필터의 순서 지정이 빠져도 통과한다(개발 중 확인). `FilterOrderTest`는 `@E2ETest`의 컨텍스트를 그대로 써서 컨텍스트를 더 띄우지 않는다. 요청 하나로 설정을 확인하는 테스트라 E2E 테스트가 아니다(`.claude/rules/testing.md`의 "테스트의 역할").
- 응용 계층 통합 테스트와 E2E 테스트는 두지 않는다. `IntegrationTest`는 `SyncAsyncConfig`로 `@Async`를 부른 스레드에서 실행해 스레드 사이의 전달을 확인하지 못한다. `AsyncIntegrationTest`는 DB를 쓰는 컨텍스트를 하나 더 띄운다. 사용자의 여정이 바뀌지 않는다.

## 구조
서비스와 DTO가 없다. 트랜잭션을 열지 않는다.

- 패키지: `com.ttadak.shared.logging`을 새로 만든다. 세 클래스를 둔다.
- `MdcFilter`: `OncePerRequestFilter`를 상속한 `@Component`다. 순서는 `Ordered.HIGHEST_PRECEDENCE`다. Spring Security의 필터 체인보다 앞이라 인증의 필터 단계가 남기는 로그에도 `traceId`가 붙는다. `traceId`를 만들어 MDC에 넣고, 응답 헤더 `X-Trace-Id`에 적고, 다음 필터를 부르고, `finally`에서 MDC를 비운다.
  - `traceId`는 `UUID`에서 `-`를 뺀 앞의 16자다.
  - MDC에 `traceId`만 넣는다. 넣는 자리에 "오류 알림을 넣을 때 알림이 읽는 값을 여기서 더한다"는 주석을 단다(2026-12-09 사용자 결정).
- `RequestLogFilter`: `OncePerRequestFilter`를 상속한 `@Component`다. 순서는 `Ordered.HIGHEST_PRECEDENCE + 1`이다. 다음 필터를 부르고 `finally`에서 요청 로그를 남긴다. `shouldNotFilter`가 `/v3/api-docs`로 시작하는 경로를 뺀다. 경로는 `getRequestURI()`의 값이라 쿼리 문자열이 없다.
- `MdcTaskDecorator`: `TaskDecorator`를 구현한 클래스다. 빈이 아니다. 꾸밀 때 부른 스레드의 MDC를 복사한다. 실행할 때 작업 스레드의 MDC를 따로 기억하고, 복사한 MDC를 넣고, 작업을 실행하고, `finally`에서 기억한 MDC로 되돌린다.
- `AsyncConfig`: `applicationTaskExecutor()`가 만드는 Executor에 `setTaskDecorator(new MdcTaskDecorator())` 한 줄을 더한다. `AsyncConfig`가 Executor를 직접 만들어, Boot는 `TaskDecorator` 빈을 이 Executor에 붙이지 않는다.
- `application.yml`: `logging.pattern.correlation`을 `"[%X{traceId:-SYSTEM}] "`로 둔다. Boot의 기본 로그 패턴이 이 값을 스레드 이름 뒤에 찍는다.
