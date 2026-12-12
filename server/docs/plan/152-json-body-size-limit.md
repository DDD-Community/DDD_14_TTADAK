# Plan: JSON 요청 본문의 크기 한도

- 상태: 승인
- spec: `docs/spec/152-json-body-size-limit.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `ErrorCode`에 `DEFAULT_PAYLOAD_TOO_LARGE`(413, INFO) 더하기 | `ErrorResponseTest`의 오류 코드 전체 매개변수 테스트가 새 코드의 상태, `code`, `message`를 확인한다 (AC-1, AC-2의 응답 모양) |
| 2 | 본문 한도 필터: multipart가 아닌 요청을 감싸고, 감싼 요청의 본문 읽기에서 한도를 확인 | 필터 테스트 (`MockHttpServletRequest`, 한도의 직전·정확히·직후 1,048,575 / 1,048,576 / 1,048,577바이트) |
| | | `Content-Length` 1,048,577: 본문을 읽기 전에 거절되고 원래 본문은 한 바이트도 읽히지 않는다 (AC-1) |
| | | `Content-Length` 없음, 본문 3MB: 1,048,577번째 바이트에서 거절되고 원래 본문의 나머지가 남는다 (AC-2) |
| | | `Content-Length` 있음·없음 각각 1,048,575와 1,048,576: 본문을 끝까지 읽는다 (AC-3) |
| | | multipart, 본문 2MB: 거절되지 않고 끝까지 읽는다 (AC-4) |
| 3 | 전역 예외 처리기 연결: 본문을 읽기 전의 거절과 Jackson이 읽는 중의 거절을 모두 413 `DEFAULT_PAYLOAD_TOO_LARGE`로 응답 | 표현 계층 테스트 (`ErrorResponseTest`의 탐침 컨트롤러): `Content-Length` 1,048,577의 JSON 요청이 413 `DEFAULT_PAYLOAD_TOO_LARGE`다 (AC-1) |
| | | 실제 서버 테스트 (`@E2ETest`, `FilterOrderTest`처럼 요청 하나로 확인): `Content-Length` 없이 나눠 보낸 2MB JSON 요청이 413 `DEFAULT_PAYLOAD_TOO_LARGE`다 (AC-2). MockMvc는 `Content-Length` 없는 요청을 만들지 못한다 |
| 4 | 본문 한도 필터가 `DispatcherServlet` 밖에서 난 한도 거절을 413 응답으로 직접 쓰기 (리뷰 확인 필요 1번) | 실제 서버 테스트 (재현 먼저): 인증 없이 `PATCH`로 보낸 form 본문 1,048,577바이트가 413 `DEFAULT_PAYLOAD_TOO_LARGE`다 (AC-5). 고치기 전은 401 `DEFAULT_UNAUTHENTICATED`와 스택 트레이스의 ERROR 로그다 |
| | | 작업 2의 필터 테스트 중 거절 사례(AC-1, AC-2)의 기대값이 "예외가 필터 밖으로 나온다"에서 "필터가 413과 `DEFAULT_PAYLOAD_TOO_LARGE`의 응답을 쓴다"로 바뀐다. 원래 본문이 남은 바이트의 확인은 그대로다 |

## 구조
서비스와 구현 계층, DTO, 트랜잭션은 없다. 모두 `shared/web`이다.

- `RequestBodyLimitFilter`(새로 만듦, `OncePerRequestFilter`, `@Order(Ordered.HIGHEST_PRECEDENCE + 2)`): `RequestLogFilter` 다음, 인증의 필터 체인 앞이다. `multipart/form-data`가 아닌 요청을 감싼 요청으로 바꿔 넘긴다. 한도 1MB는 이 클래스의 상수다.
- 감싼 요청(필터 안의 클래스): `getInputStream`과 `getReader`가 본문을 읽을 때 한도를 확인한다.
  - `Content-Length`가 한도를 넘으면 원래 본문을 읽지 않고 `CustomException(DEFAULT_PAYLOAD_TOO_LARGE)`를 던진다.
  - 그 밖은 읽은 바이트를 세는 스트림을 돌려준다. 센 바이트가 한도를 넘으면 `CustomException(DEFAULT_PAYLOAD_TOO_LARGE)`를 던진다.
- 필터는 체인에서 올라온 `CustomException(DEFAULT_PAYLOAD_TOO_LARGE)`를 잡아, `SecurityConfig`의 인증 거절처럼 `JsonMapper`로 413 `ApiResponse`를 직접 쓴다. `DispatcherServlet` 안의 거절은 `GlobalExceptionHandler`가 응답하므로, 필터에 닿는 것은 그 밖에서 본문을 읽은 때(Spring의 `FormContentFilter`가 PUT·PATCH·DELETE의 form 본문을 읽는 때)뿐이다.
- `GlobalExceptionHandler`: Jackson이 본문을 읽다가 난 예외를 감싸 `HttpMessageNotReadableException`으로 오면, 원인에서 `CustomException`을 찾아 그 오류 코드로 응답한다. 감싸지 않고 오면 지금의 `CustomException` 처리를 그대로 탄다.
- 거절은 본문을 읽는 때에 일어난다. 그래서 본문을 읽기 전에 끝나는 요청(인증 거절 등)은 한도와 상관없이 지금의 응답이다.
