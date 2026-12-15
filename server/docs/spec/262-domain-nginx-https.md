# Spec: 도메인과 Nginx, HTTPS 구성

- 상태: 승인
- 관련: 티켓 #262, 에픽 #212, ADR-0016(운영 환경과 배포)의 "Nginx", "바깥 연결", "런북", ADR-0007(오류 응답)

## 목표
프론트가 `https://api.ddadak.cloud`로 API를 부른다. Nginx는 허용한 요청만 앱에 넘기고, 앱이 답하지 못할 때도 프론트가 읽는 형식으로 오류를 돌려준다.

## 범위
- 할 것:
  - Nginx 설정을 `server/infra/nginx/conf.d/`에 더하고, `compose.yaml`이 그 폴더를 읽기 전용으로 마운트한다. 설정은 ADR-0016의 "Nginx"를 따른다.
    - 버스트 안의 요청은 기다리지 않고 바로 처리하고, 버스트를 넘으면 429다.
    - Nginx는 앱이 없어도 뜬다. 배포가 `api` 컨테이너를 새로 만들어 주소가 바뀌어도 Nginx를 다시 띄우지 않는다.
    - 앱도 `X-Content-Type-Options`를 붙이므로, Nginx는 앱의 것을 빼고 하나만 내보낸다.
    - 접속 기록의 항목은 시각, 접속한 IP, 메서드, 경로(쿼리 문자열 제외), 상태, `upstream_status`, 걸린 시간, 응답 크기, 앱의 요청 식별자(`X-Trace-Id`)다.
  - 앱이 멈춘 동안에는 Nginx가 브라우저의 사전 요청에 204로 답한다. 사전 요청이 실패하면 브라우저가 본 요청을 보내지 않아, 프론트가 503 본문을 읽지 못한다.
  - nginx의 healthcheck를 컨테이너 안에서만 듣는 포트로 바꾼다. 등록하지 않은 `Host`를 끊으면 지금의 healthcheck가 실패한다. 이 확인은 앱의 상태를 보지 않는다.
  - 공통 오류 코드 `DEFAULT_TOO_MANY_REQUESTS`(429)와 `DEFAULT_SERVICE_UNAVAILABLE`(503)을 ADR-0007의 값으로 `ErrorCode`에 더한다.
  - 앱의 CORS 허용 메서드에 `PUT`을 더한다(2026-12-15 사용자 결정). 칸 수 남기기(`PUT /api/study-records/{studyRecordId}/cell-counts`)가 `PUT`이다.
  - 런북에 바깥 연결을 더한다: Cloudflare 관리 화면의 설정 값, Tunnel 토큰 넣기, `cloudflared` 띄우기, Google OAuth의 승인된 출처, Nginx 설정을 바꾼 뒤 반영하기, 장애 대응.
  - ADR-0016과 ADR-0007을 고친다.
- 안 할 것:
  - 실제 도메인에서 `/actuator/health`가 `UP`인지 확인하는 것. 운영 `api`는 첫 마이그레이션이 있어야 뜬다. #268이 확인한다(2026-12-15 사용자 결정).
  - 서버 기기, Tunnel, Cloudflare가 멈춘 때의 응답. 요청이 Nginx까지 오지 않아 프론트는 네트워크 오류를 받는다.
  - ADR-0016의 표에 없는 Nginx의 오류(예: 요청 헤더가 너무 커서 나는 400)를 JSON으로 바꾸는 것. Nginx의 기본 HTML이 나간다.
  - 100MB를 넘는 요청의 응답. Cloudflare가 Nginx보다 먼저 거절한다.
  - 여러 사람이 IP 하나를 함께 쓰는 경우의 한도(ADR-0016에서 정하지 않음). UT 참가자가 한 와이파이를 쓰면 업로드와 나누기를 합쳐 1분에 5번(버스트 3)을 함께 쓴다.
  - 로그를 30일 보관하는 것. #265의 일이다.
  - API 계약의 변경. 두 코드는 모든 API에 똑같이 나오고 API마다의 응답은 바뀌지 않는다. 프론트에는 PR 본문으로 알린다.
  - 프론트의 운영 API 주소(`client/.env.production`)를 바꾸는 것. 프론트의 일이다.
- 먼저 필요: #267(병합됨)

Cloudflare의 네임서버, 세 레코드, 리다이렉트 규칙, Always Use HTTPS, 최소 TLS 1.2, Bot Fight Mode 끔, Tunnel의 주소 연결은 2026-12-15에 사람이 마쳤다.

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | `/api/` 아래와 `/actuator/health`를 부른다 | 앱의 응답이 그대로 온다. 앱이 만든 404도 앱의 본문이다 |
| AC-2 | 그 밖의 경로(예: `/v3/api-docs`, `/actuator/env`, `/`)를 부른다 | 앱에 닿지 않고 404 `DEFAULT_NOT_FOUND`가 온다 |
| AC-3 | 등록한 도메인이 아닌 `Host`로 부른다 | 응답 없이 연결이 끊긴다 |
| AC-4 | 본문이 25MB를 넘고 30MB 이하인 업로드, 30MB를 넘는 업로드를 보낸다 | 앞은 앱의 400 `MATERIAL_FILE_TOO_LARGE`, 뒤는 413 `DEFAULT_PAYLOAD_TOO_LARGE`가 온다 |
| AC-5 | 같은 IP로 `POST /api/materials`나 `POST /api/materials/{materialId}/splits`, `/api/auth/` 아래, 그 밖의 API를 한도와 버스트를 넘겨 부른다 | 넘은 요청에 429 `DEFAULT_TOO_MANY_REQUESTS`가 온다. 다른 IP의 요청은 처리된다 |
| AC-6 | 업로드의 한도를 넘긴 IP로 `GET /api/materials`와 사전 요청(`OPTIONS /api/materials`)을 보낸다 | 429가 아니다 |
| AC-7 | `api` 컨테이너가 없거나, 앱이 60초 안에 답하지 않는다 | 503 `DEFAULT_SERVICE_UNAVAILABLE`이 온다. `api`를 새로 띄우면 Nginx를 다시 띄우지 않아도 앱의 응답이 온다 |
| AC-16 | 앱이 멈춘 동안 다른 출처의 브라우저처럼 사전 요청(`OPTIONS`)을 보낸다 | 204가 오고, 모든 출처, 앱이 허용하는 메서드, `Authorization`과 `Content-Type` 헤더를 허용한다. 앱이 떠 있으면 사전 요청에는 앱이 답한다 |
| AC-8 | Nginx가 만드는 404, 413, 429, 503의 상태와 본문을 앱이 같은 오류 코드로 만드는 것과 견준다 | 같다 |
| AC-9 | Nginx가 만든 404, 413, 429, 503과 앱의 응답의 헤더를 본다 | 모두 `X-Content-Type-Options: nosniff`가 하나이고 Nginx의 버전이 없다. Nginx가 만든 것에는 `Access-Control-Allow-Origin: *`가 있고, 앱의 응답에는 앱이 붙인 CORS 헤더만 있다 |
| AC-10 | `edge` 네트워크에서 `CF-Connecting-IP`와 `X-Forwarded-For`를 넣어 부른다 | 요청 제한과 접속 기록은 `CF-Connecting-IP`를 쓴다. 앱이 받는 `X-Forwarded-For`도 그 값 하나다 |
| AC-11 | 쿼리 문자열이 있는 요청의 접속 기록을 본다 | "할 것"의 항목을 가진 JSON 한 줄이다. 쿼리 문자열이 없고, 503에는 앱의 원래 상태가 있다. `api` 컨테이너가 없으면 비어 있다 |
| AC-12 | 허용한 출처가 `PUT`의 사전 요청을 보낸다 | 허용 메서드에 `PUT`이 있다 |
| AC-13 | 서버 기기에서 런북대로 `nginx`와 `cloudflared`를 띄운다 | `nginx`가 healthy다. 인터넷에서 `https://api.ddadak.cloud`의 허용하지 않은 경로는 404 JSON, 앱의 경로는 503 JSON이다. 접속 기록의 IP는 부른 쪽의 공인 IP이고, 요청에 넣은 `X-Forwarded-For`의 값이 아니다 |
| AC-14 | 인터넷에서 `http://api.ddadak.cloud`, `https://ddadak.cloud/경로`, TLS 1.1로 부른다 | 앞의 둘은 각각 `https://api.ddadak.cloud`와 `https://www.ddadak.cloud/경로`로 301이고, TLS 1.1은 연결되지 않는다 |
| AC-15 | [문서] `server/infra/README.md` | "할 것"의 런북 항목이 모두 있고, 단계마다 확인 명령과 기대 결과가 있다. Tunnel 토큰과 서버 기기의 이름, 주소, 계정 이름이 없다 |

## API
새 API는 없다. 모든 API에 아래 두 오류가 더해진다. 형식은 ADR-0007이다.

```json
{
  "result": "ERROR",
  "data": null,
  "error": {
    "status": 429,
    "code": "DEFAULT_TOO_MANY_REQUESTS",
    "message": "요청이 너무 많습니다. 잠시 뒤 다시 시도해 주세요.",
    "data": null
  }
}
```

503 `DEFAULT_SERVICE_UNAVAILABLE`도 같은 모양이다.

## 데이터 변경
없음.

## 정해야 할 것
없음.
