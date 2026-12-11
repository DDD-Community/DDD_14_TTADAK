# Plan: 방화벽이 거절한 요청의 응답

- 상태: 승인
- spec: `docs/spec/134-firewall-rejected-response.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 방화벽이 거절한 요청에 400 오류 응답을 바로 내린다 | 표현 계층 테스트 `FirewallRejectionTest`: 인증 없이 `GET /api/members;x=1/me`를 부르면 400이고, 본문이 `ApiResponse`의 오류 모양이며 `error.status`가 400, `error.code`가 `DEFAULT_MALFORMED_REQUEST`, `error.message`가 "요청 형식이 올바르지 않습니다."다 (AC-1) |
| | | E2E 테스트 `FirewallRejectionLogTest`: 실제 서버에 같은 요청을 보내면 응답이 400이고, 같은 요청 식별자의 요청 로그가 `[HTTP] GET /api/members;x=1/me → 400`이다 (AC-2) |

## 구조
서비스, 구현 계층, DTO, 트랜잭션은 없다. 모두 `shared/security`다.

- `SecurityConfig`: `RequestRejectedHandler` 빈 하나를 더한다. Spring Security의 `WebSecurityConfiguration`이 이 타입의 빈을 방화벽의 거절 처리기로 받는다. 지금의 기본 처리기는 `response.sendError(400)`을 불러 서블릿 컨테이너가 `/error`로 다시 보내게 한다. 새 처리기는 `sendError`를 쓰지 않고 `DEFAULT_MALFORMED_REQUEST`의 상태와 `ApiResponse`를 응답에 바로 쓴다.
- 오류 응답을 쓰는 코드는 `unauthenticated` 진입점과 새 처리기가 같이 쓴다. 로그와 응답 쓰기를 `ErrorCode`를 받는 private 메서드 하나로 모은다. 로그는 오류 코드, 메서드, 경로를 남기고, 수준은 오류 코드의 로그 수준을 따른다.
- `FirewallRejectionTest`는 `SecurityConfigTest`처럼 `@WebMvcTest`에 `SecurityConfig`, `JwtConfig`를 `@Import`한다.
- `FirewallRejectionLogTest`는 `FilterOrderTest`처럼 `@E2ETest`로 실제 서버를 쓰고, 출력에서 요청 식별자로 요청 로그를 찾는다.
- MockMvc에는 `/error`로 다시 보내는 단계가 없다. 그래서 고치기 전의 AC-1은 상태 400에 빈 본문이라 본문 확인에서 실패한다. 401이 나오던 흐름은 `FirewallRejectionLogTest`가 실제 서버로 확인한다. 거절 처리기 빈을 빼면 이 테스트는 401로 실패한다.
