# Spec: 헬스체크와 운영 설정

- 상태: 승인
- 관련: 티켓 #213, 에픽 #212, `docs/architecture.md`의 "배포", `.claude/rules/api-design.md`의 "경로와 메서드"

## 목표
서버는 살아 있는지를 인증 없이 외부에서 확인할 수 있게 한다. 서버는 종료할 때 처리 중인 요청을 끝낸 뒤 종료한다. 서버는 프록시(nginx) 뒤에서도 요청이 HTTPS였는지를 읽는다. 서버는 클라이언트 주소를 쓰지 않는다. 접속 IP는 nginx 접근 로그에 남는다. 이유는 이렇다. nginx가 HTTPS를 끝내면 서버는 모든 요청을 HTTP로 받는다. 서버가 헤더를 읽지 않으면 요청이 HTTPS일 때만 붙는 보안 헤더 `Strict-Transport-Security`가 응답에서 빠진다.

## 범위
- 할 것:
  - 헬스 경로 `GET /actuator/health`를 만든다. 서버가 정상이면 200이다.
  - 헬스 경로를 인증 없이 부를 수 있게 한다. 그 밖의 actuator 경로는 열지 않는다.
  - 헬스 경로의 요청은 요청 로그를 남기지 않는다.
  - 서버가 종료할 때 처리 중인 요청이 끝난 뒤 종료하게 한다.
  - 서버가 `X-Forwarded-Proto` 헤더로 요청이 HTTPS였는지 읽게 한다. 같은 설정이 `X-Forwarded-For`도 함께 읽지만 서버는 그 주소를 쓰지 않는다.
  - `docs/architecture.md`의 "배포"와 `.claude/rules/api-design.md`의 경로 규칙에 위 내용을 맞춘다.
- 안 할 것:
  - 헬스 응답의 상세 내용(DB, 디스크의 개별 상태). 응답은 전체 상태 하나만 담는다.
  - 라이브니스와 레디니스 구분(`/actuator/health/liveness`, `/actuator/health/readiness`). 외부의 확인 대상이 하나라 나누지 않는다.
  - 관리용 포트의 분리. 헬스 경로는 서비스 포트를 쓴다.
  - 종료 대기 시간의 변경. Spring Boot의 기본값(30초)을 그대로 쓴다.
  - 컨테이너의 헬스체크 설정. #214가 맡는다.
  - 모니터링, 다운 알림. 에픽 #212의 다른 일이다.
  - nginx 설정. 서버가 읽는 헤더는 `X-Forwarded-For`와 `X-Forwarded-Proto`이고, 프록시가 이 헤더를 붙이는 일은 배포의 몫이다.
  - 서버가 클라이언트 주소를 로그에 남기는 일. 접속 IP는 nginx 접근 로그에 남기고 30일 보관한다. 서버의 요청 로그는 주소를 남기지 않는다.
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 서버가 정상일 때 인증 없이 `GET /actuator/health`를 부른다 | 200과 전체 상태 `UP`을 받는다 |
| AC-2 | 액세스 토큰 없이 헬스 경로가 아닌 actuator 경로(`/actuator/env`)를 부른다 | 401 `DEFAULT_UNAUTHENTICATED`를 받는다 |
| AC-3 | 설정 파일(`application.yml`)의 actuator 노출 목록 | 웹으로 노출하는 엔드포인트는 `health` 하나다. 운영(`prod`)도 같다 |
| AC-4 | 설정 파일의 서버 종료 방식 | `graceful`이다. 서버는 종료할 때 처리 중인 요청이 끝난 뒤 종료한다 |
| AC-5 | 설정 파일의 프록시 헤더 처리 | `forward-headers-strategy`가 `native`다 |
| AC-6 | 클라이언트가 `/actuator/health`를 요청한다 | 서버가 요청 로그를 남기지 않는다 |

## API
| 항목 | 값 |
|---|---|
| 요청 | `GET /actuator/health`. 요청 본문과 헤더의 요구는 없다 |
| 인증 | 없음. 이 경로만 인증 없이 연다 |
| 응답 | 200, 본문은 `{"status":"UP"}` |
| 비정상 | 서버의 상태가 `UP`이 아니면 503이다. 본문은 `{"status":"DOWN"}`이다 |

```json
{
  "status": "UP"
}
```

경로가 `/api`로 시작하지 않는 것은 `.claude/rules/api-design.md`의 경로 규칙의 예외다. 이 경로는 클라이언트(프론트)가 아니라 서버를 운영하는 도구(외부의 상태 확인, 다운 알림)가 부른다. 응답의 모양은 Spring Boot Actuator가 정한다. 그래서 공통 응답(`ApiResponse`)을 쓰지 않는다. API 계약(`docs/api/openapi.yml`)은 프론트가 쓰는 API만 담아 이 경로를 넣지 않는다.

## 데이터 변경
없음.

## 정해야 할 것
없음.
