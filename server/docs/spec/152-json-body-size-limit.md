# Spec: JSON 요청 본문의 크기 한도

- 상태: 승인
- 관련: ADR-0007, LOG-410 글자 수, #86 리뷰

## 목표
서버는 크기 한도를 넘은 요청 본문을 다 읽기 전에 거절한다. 글자 수(LOG-410 글자 수)는 줄바꿈을 세지 않는다. 그래서 줄바꿈 수백만 개로 채운 글이 글자 수 검사를 지나 저장되는 일이 있다. 이 티켓은 그 크기를 본문의 바이트로 막는다.

## 범위
- 할 것:
  - multipart(`multipart/form-data`)가 아닌 모든 요청 본문의 한도 1MB(1 × 1,024 × 1,024바이트, 2026-12-10 사용자 결정)
  - `Content-Length` 헤더가 있는 요청: 본문을 읽기 전의 거절
  - `Content-Length` 헤더가 없는 요청(chunked): 읽으며 센 바이트가 한도를 넘는 때의 거절(2026-12-10 사용자 결정)
  - 거절의 응답: 새 공통 오류 코드 `DEFAULT_PAYLOAD_TOO_LARGE`(413)(ADR-0007, 2026-12-10 사용자 결정)
- 안 할 것:
  - multipart의 한도. 파일 하나와 합계 20MB, 요청 25MB(#53 AC-8)가 그대로다
  - 글자 수 규칙(LOG-410 글자 수)의 변경. 한도 안의 줄바꿈은 그대로 받는다. 예: `"가"`와 줄바꿈 40만 개(JSON의 `\n` 2바이트씩, 약 800KB)는 글자 수 1로 받는다
  - 본문을 읽지 않고 끝나는 요청의 한도 검사. 예: 인증 없는 JSON 요청은 본문의 크기와 상관없이 401 `DEFAULT_UNAUTHENTICATED`이고, 본문을 받지 않는 API는 본문을 무시한다
  - POST로 보낸 form 본문(`application/x-www-form-urlencoded`)의 1MB 한도. 서블릿 컨테이너(Tomcat)가 이 한도를 지나 본문을 직접 읽고, 그 한도는 Tomcat의 기본값 2MB다. 우리 API는 JSON만 받아 이 요청을 415 `DEFAULT_UNSUPPORTED_MEDIA_TYPE`로 거절하고 저장하지 않는다(2026-12-10 사용자 결정)
  - API 계약(`docs/api/openapi.yml`)과 `XxxControllerDocs`에 413을 적기. 415 `DEFAULT_UNSUPPORTED_MEDIA_TYPE`처럼 모든 API에 공통인 오류는 API마다 적지 않는다
- 먼저 필요: 없음. 의존에 적힌 #86과 따로 main에서 한다(2026-12-10 사용자 결정)

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | `Content-Length`가 1MB(1,048,576바이트)를 넘는 JSON 요청 | 서버는 본문을 읽지 않고 413 `DEFAULT_PAYLOAD_TOO_LARGE`로 거절한다 |
| AC-2 | `Content-Length` 없이 보낸 JSON 요청의 본문이 1MB를 넘는다 | 서버는 1MB의 다음 바이트를 읽은 때 읽기를 멈추고 413 `DEFAULT_PAYLOAD_TOO_LARGE`로 거절한다. 나머지 본문은 읽지 않는다 |
| AC-3 | `Content-Length`가 있든 없든 JSON 요청의 본문이 1MB 이하다 | 한도로 거절되지 않고 API가 요청을 처리한다. 정확히 1MB는 받는다 |
| AC-4 | 1MB를 넘는 multipart 요청 | 1MB 한도로 거절되지 않는다 |
| AC-5 | PUT, PATCH, DELETE로 보낸 form 본문(`application/x-www-form-urlencoded`)이 1MB를 넘는다 | 서버는 인증과 상관없이 413 `DEFAULT_PAYLOAD_TOO_LARGE`로 거절한다. Spring이 인증보다 먼저 이 본문을 읽기 때문이다(2026-12-10 사용자 결정) |

## API
모든 API에 공통이다. 한도를 넘은 요청의 응답은 이렇다.

```json
{
  "result": "ERROR",
  "data": null,
  "error": {
    "status": 413,
    "code": "DEFAULT_PAYLOAD_TOO_LARGE",
    "message": "요청 본문이 너무 큽니다.",
    "data": null
  }
}
```

이 티켓은 API 계약을 바꾸지 않는다.

## 데이터 변경
없음.

## 정해야 할 것
없음.
