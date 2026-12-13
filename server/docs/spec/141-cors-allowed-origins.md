# Spec: 프론트 출처의 CORS 허용

- 상태: 승인
- 관련: #141, 리프레시 토큰의 쿠키 전환 보류(2026-12-09 담당자 결정)

## 목표
서버는 설정 값에 적은 출처의 요청만 브라우저가 읽게 허용한다. 지금은 CORS 설정이 없어, 프론트의 개발 서버(`http://localhost:5173`)가 서버(`http://localhost:8080`)의 API를 브라우저에서 부르지 못한다.

## 범위
- 할 것:
  - 허용할 출처의 목록을 설정 값(`ttadak.cors.allowed-origins`)으로 받는다. 값이 없으면 허용하는 출처가 없다
  - 허용한 출처의 사전 요청(preflight)은 인증 없이 통과한다
  - 허용하는 메서드는 GET, POST, PATCH, DELETE다. API 계약(`docs/api/openapi.yml`)이 쓰는 메서드와 같다
  - 허용하는 요청 헤더는 `Authorization`과 `Content-Type`이다
  - 허용한 출처의 요청은 인증 거절(401)의 응답에도 허용 헤더를 받는다. 프론트가 401을 읽고 토큰을 다시 받으려면 필요하다
  - 로컬 설정(`application-local.yml`)에 프론트 개발 서버의 출처 `http://localhost:5173`을 등록한다
- 안 할 것:
  - 자격 증명(쿠키) 허용. 리프레시 토큰은 지금 응답 본문으로 내려서 필요 없다. 쿠키로 바꿀 때 더한다(2026-12-09 담당자 결정)
  - 배포 환경의 출처 등록. 배포 도메인이 정해지지 않았다. 정해지면 환경 변수 `TTADAK_CORS_ALLOWED_ORIGINS`로 넣는다. 코드를 고치지 않는다
  - 사전 요청 결과의 캐시 시간(`Access-Control-Max-Age`)과 브라우저에 노출할 응답 헤더(`Access-Control-Expose-Headers`)
  - 허용하지 않은 출처의 거절 응답을 공통 오류 응답(`ApiResponse`)의 모양으로 바꾸기. Spring Security의 CORS 필터가 403과 짧은 안내 문구로 응답한다
  - 출처 대조의 세부 규칙. 예: 끝의 `/`, 대소문자, 포트의 생략. 설정에 적은 값과 요청의 `Origin` 헤더 값이 같아야 한다
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 허용한 출처가 인증 없이 사전 요청(`OPTIONS`)을 보낸다 | 서버는 200으로 응답한다. 응답에 그 출처의 `Access-Control-Allow-Origin`, 허용 메서드(GET, POST, PATCH, DELETE), 허용 헤더(`Authorization`, `Content-Type`)가 있고 `Access-Control-Allow-Credentials`는 없다 |
| AC-2 | 허용한 출처가 액세스 토큰을 붙인 본 요청을 보낸다 | API가 요청을 처리한다. 응답에 그 출처의 `Access-Control-Allow-Origin`이 있고 `Access-Control-Allow-Credentials`는 없다 |
| AC-3 | 허용한 출처가 액세스 토큰 없이 인증이 필요한 API를 부른다 | 서버는 401 `DEFAULT_UNAUTHENTICATED`로 응답한다. 응답에 그 출처의 `Access-Control-Allow-Origin`이 있다 |
| AC-4 | 허용하지 않은 출처가 사전 요청이나 본 요청을 보낸다 | 서버는 403으로 거절한다. 응답에 `Access-Control-Allow-Origin`이 없다 |
| AC-5 | `ttadak.cors.allowed-origins`가 없다 | 서버는 어떤 출처도 허용하지 않는다. AC-4와 같이 거절한다 |
| AC-6 | [문서] 로컬 설정 | `application-local.yml`의 `ttadak.cors.allowed-origins`에 `http://localhost:5173`이 있다 |

AC-1, AC-2, AC-4는 설정에 출처를 둘 적고 둘 다 확인한다. 출처를 코드가 아닌 설정 값으로 바꾸는 것이 티켓의 완료 조건이다.

## API
모든 API에 공통이다. 새 경로, 요청값, 응답값은 없다. 이 티켓은 API 계약을 바꾸지 않는다. 사전 요청의 응답 헤더는 이렇다.

```
Access-Control-Allow-Origin: http://localhost:5173
Access-Control-Allow-Methods: GET,POST,PATCH,DELETE
Access-Control-Allow-Headers: Authorization,Content-Type
```

## 데이터 변경
없음.

## 정해야 할 것
- 프론트 개발 서버의 포트가 5173인지 프론트에 확인한다. `client/vite.config.ts`에 포트 설정이 없고 `dev` 명령이 `vite`라서 Vite 기본값으로 보인다. 다르면 `application-local.yml`의 값만 고친다.
