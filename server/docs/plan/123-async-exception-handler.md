# Plan: 비동기 작업의 예외를 팀 형식으로 남기는 처리기

- 상태: 승인
- spec: `docs/spec/123-async-exception-handler.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 비동기 예외 처리기 `shared/error/AsyncExceptionHandler` | 단위 테스트 (처리기를 직접 부르고 처리기의 로그를 받는다): AC-1 (`DEFAULT_INTERNAL_ERROR`는 ERROR, `DEFAULT_FORBIDDEN`은 WARN, `DEFAULT_NOT_FOUND`는 INFO. 로그가 하나이고 `code`, `message`, `method=클래스.메서드`, `params`가 있다). AC-2 (`IllegalStateException`이면 ERROR인 로그가 하나이고 `method`, `params`가 있고, 로그에 그 예외가 붙어 있다) |
| 2 | `AsyncConfig`가 처리기를 등록 | 리스너 통합 테스트 (`MaterialExtractedListenerTest`에 더한다): AC-3 (자료 본문이 없는 SPLITTING인 자료의 이벤트를 트랜잭션 안에서 내고 커밋하면, 기다린 뒤 처리기의 로그가 하나이고 ERROR이며 `code=DEFAULT_INTERNAL_ERROR`, `message=자료 본문 없음 - materialId=<식별자>`, `method=MaterialExtractedListener.splitDraft`, `params=[MaterialExtractedEvent[materialId=<식별자>]]`가 있다) |
| 3 | `AsyncConfig`가 Executor 빈을 만들어 비동기 작업에 쓴다 | 리스너 통합 테스트 (`MaterialExtractedListenerTest`에 더한다): AC-4 (SPLITTING인 자료의 이벤트를 트랜잭션 안에서 내고 커밋하면, 기다린 뒤 가짜 AI를 부른 스레드의 이름이 `ttadak-async-`로 시작한다). |
| 4 | 테스트 설정 `SyncAsyncConfig`가 `AsyncConfig`의 Executor 빈을 부른 스레드에서 실행하는 Executor로 바꾼다 | #87의 `MaterialServiceTest`를 포함한 전체 테스트가 통과한다. 테스트 설정이라 테스트를 따로 두지 않는다 |

- 처리기의 로그는 Logback의 `ListAppender`로 받는다. 기준 코드는 `GlobalExceptionHandlerLogTest`다.
- 작업 2의 테스트는 비동기로 끝나는 일을 Awaitility로 기다린다. `sleep`을 쓰지 않는다.
- 자료 본문이 없는 SPLITTING인 자료는 지금의 코드로 만들 수 없다(`docs/spec/82-ai-split-draft.md`). 작업 2의 테스트는 자료만 저장하고 처리 상태를 SQL로 바꿔 만든다. 실제 리스너에서 예외가 빠져나오게 하는 방법이 이것뿐이고, 확인하는 것은 그 상태의 처리가 아니라 처리기의 등록이다.
- 작업 3의 AC-4는 가짜 AI(`FakeSectionSplitter`)가 자기를 부른 스레드의 이름을 기록하게 해서 확인한다.
- 테스트의 `@Covers`는 `123:AC-번호`로 적는다.

## 구조
서비스, DTO, 트랜잭션은 바뀌지 않는다.

```
@Async 메서드 (지금은 MaterialExtractor.extract와 MaterialExtractedListener.splitDraft)
  └─ 예외가 빠져나옴
       └─ AsyncExceptionHandler.handleUncaughtException(예외, 메서드, 인자)
            ├─ CustomException  → 오류 코드의 로그 수준
            └─ 그 밖            → ERROR
```

| 계층 | 클래스 | 역할 |
|---|---|---|
| 공통 (`shared/error`) | `AsyncExceptionHandler` | Spring의 `AsyncUncaughtExceptionHandler`를 구현한다. `CustomException`은 오류 코드의 로그 수준으로, 그 밖의 예외는 ERROR로 남긴다. 두 경우 모두 예외를 로그에 함께 넘긴다(전역 예외 처리기와 같다) |
| 설정 (`shared/config`) | `AsyncConfig` | `AsyncConfigurer`를 구현해 처리기와 Executor를 등록한다. Executor는 `ThreadPoolTaskExecutor`로 만든 빈이고 이름은 `applicationTaskExecutor`다. 빈의 타입은 `TaskExecutor`로 선언해, 테스트 설정이 다른 Executor로 바꿀 수 있다. 이 빈이 있으면 Spring Boot는 기본 Executor를 만들지 않는다. `getAsyncExecutor`가 이 빈을 돌려준다 |
| 테스트 설정 (`src/test`의 `shared`) | `SyncAsyncConfig` | `@IntegrationTest`의 테스트는 `@Async` 메서드를 부른 스레드에서 실행한다(#87). 지금은 `SyncTaskExecutor` 빈을 따로 등록해 Spring Boot의 기본 Executor를 대신한다. `AsyncConfig`가 Executor 빈을 직접 돌려주면 이 방법이 통하지 않는다. 이름이 `applicationTaskExecutor`인 빈을 `SyncTaskExecutor`로 바꾸는 `BeanPostProcessor`로 고친다 |

- 로그: `[AsyncExceptionHandler] 비동기 작업 실패 - code={}, message={}, method={}, params={}`, `[AsyncExceptionHandler] 처리되지 않은 비동기 예외 - method={}, params={}`.
- Executor의 값: 기본 스레드 수 10, 최대 스레드 수 10, 스레드 이름의 접두사 `ttadak-async-`, 종료할 때 작업을 기다림, 기다리는 시간 30초. 대기열의 크기는 정하지 않아 상한이 없다.
- Executor에는 `TaskDecorator`를 붙이지 않는다. Spring Boot는 직접 만든 Executor에 `TaskDecorator` 빈을 붙이지 않으므로, #126은 이 빈에 직접 붙인다.
- `AsyncConfig`의 클래스 주석과 테스트 어노테이션(`IntegrationTest`, `AsyncIntegrationTest`)의 주석은 "Spring Boot의 기본 실행기"라고 적고 있다. 작업 3과 작업 4에서 함께 고친다.
- `method`는 메서드를 선언한 클래스의 단순 이름과 메서드의 이름을 점으로 이은 값이다. `params`는 인자의 배열을 문자열로 바꾼 값이다.
