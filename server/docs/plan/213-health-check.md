# Plan: 헬스체크와 운영 설정

- 상태: 승인
- spec: `docs/spec/213-health-check.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `build.gradle.kts`에 `spring-boot-starter-actuator`를 더한다. `application.yml`에 `management.endpoints.web.exposure.include: health`를 적는다. `SecurityConfig`의 공개 경로에 `GET /actuator/health`를 더한다 | 실제 서버 테스트(`shared/security`, `@E2ETest`): 인증 없이 부르면 200과 `UP`이다 (AC-1). 토큰 없이 `/actuator/env`를 부르면 401 `DEFAULT_UNAUTHENTICATED`다 (AC-2). 설정 파일 테스트(`shared/config`의 `ProfileConfigTest`): 노출 목록이 `health` 하나다 (AC-3) |
| 2 | `application.yml`에 `server.shutdown: graceful`을 적는다 | 설정 파일 테스트: `server.shutdown`이 `graceful`이다 (AC-4). 종료 때 요청이 끝나는 동작은 Spring Boot의 기능이라 확인하지 않는다. 실제 종료는 실행으로 확인하고 일지에 적는다 |
| 3 | `application.yml`에 `server.forward-headers-strategy: native`를 적는다 | 설정 파일 테스트: `server.forward-headers-strategy`가 `native`다 (AC-5) |
| 4 | `RequestLogFilter`가 헬스 경로(`/actuator/health`)의 요청을 걸러 낸다 | 표현 계층 테스트(`RequestLogFilterTest`): `/actuator/health` 요청은 요청 로그를 남기지 않는다 (AC-6). 기존 API 문서 경로의 테스트에 같은 모양으로 더한다 |
| 5 | `docs/architecture.md`의 "배포"에 헬스 경로, 종료 방식, 프록시 헤더를 적는다. `.claude/rules/api-design.md`의 "모든 경로는 `/api`로 시작" 요구에 예외를 적는다 | [문서] 두 문서의 문장이 spec과 같다. 검색으로 `/api`로 시작하지 않는 경로를 적은 다른 곳을 찾아 맞춘다 |

## 구조
서비스, 구현 계층, DTO, 트랜잭션은 없다.

- `SecurityConfig`(`shared/security`): `PUBLIC_PATHS`에 `PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/health")`를 더한다. 이 목록 하나가 허용 설정과 액세스 토큰 헤더 읽기를 맡는다. `/actuator/health/**`는 열지 않는다.
- `RequestLogFilter`(`shared/logging`): 걸러 내는 경로를 API 문서 하나에서 둘로 늘린다. 경로 상수를 목록으로 바꾼다.
- 실제 서버 테스트는 `ApiDocsAccessTest`와 같은 모양으로 `HealthCheckAccessTest`를 `shared/security`에 둔다. 상태 `UP`은 테스트 DB(Testcontainers)가 떠 있어야 나온다.
- 설정 파일 테스트는 기존 `ProfileConfigTest`에 더한다. `application.yml`을 `YamlPropertySourceLoader`로 읽는다.
