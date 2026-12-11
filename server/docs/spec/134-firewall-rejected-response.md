# Spec: 방화벽이 거절한 요청의 응답

- 상태: 승인
- 관련: #134, ADR-0007(요구 24, 26)

## 목표
Spring Security의 방화벽이 URL을 거절한 요청에 서버는 400 `DEFAULT_MALFORMED_REQUEST`의 공통 오류 응답(`ApiResponse`)을 내린다. 지금은 방화벽이 400으로 끝낸 요청을 서블릿 컨테이너가 `/error`로 다시 보내고, 인증이 필요한 `/error`가 거절해 클라이언트가 401 `DEFAULT_UNAUTHENTICATED`를 받는다. 요청 로그에는 400이 남아 응답과 어긋난다.

## 범위
- 할 것:
  - 방화벽이 거절한 요청에 400 `DEFAULT_MALFORMED_REQUEST`의 공통 오류 응답을 바로 내린다. `/error`로 보내지 않는다
  - 거절한 요청의 요청 로그 상태가 응답의 상태와 같다
- 안 할 것:
  - `/error`를 인증 없이 열기. 방화벽의 거절이 `/error`를 거치지 않아 필요 없다
  - `/error`로 간 요청의 로그에 `traceId` 붙이기. 방화벽의 거절이 `/error`를 거치지 않아 필요 없다
  - 방화벽이 아닌 곳이 요청을 거절한 응답. 예: Tomcat이 요청 줄을 읽지 못해 끝낸 요청. 이 요청이 `/error`를 거쳐 401이 되는지 확인하지 않았다
  - 방화벽이 거절하는 URL의 종류를 바꾸기. Spring Security의 기본 규칙을 그대로 쓴다
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 방화벽이 거절하는 URL(예: 경로에 `;`가 든 `GET /api/members;x=1/me`)을 인증 없이 부른다 | 서버는 400으로 응답한다. 본문은 `ApiResponse`의 오류 모양이고 `error.status`는 400, `error.code`는 `DEFAULT_MALFORMED_REQUEST`, `error.message`는 "요청 형식이 올바르지 않습니다."다 |
| AC-2 | AC-1의 요청이 끝난다 | 요청 로그(`[HTTP] GET /api/members;x=1/me → 400`)의 상태가 응답의 상태와 같다 |

## API
모든 API에 공통이다. 새 경로, 요청값, 응답값은 없다. 이 티켓은 API 계약을 바꾸지 않는다. 오류 응답의 예는 이렇다.

```
HTTP/1.1 400
Content-Type: application/json

{
  "result": "ERROR",
  "data": null,
  "error": {
    "status": 400,
    "code": "DEFAULT_MALFORMED_REQUEST",
    "message": "요청 형식이 올바르지 않습니다.",
    "data": null
  }
}
```

## 데이터 변경
없음.
