# Plan: 도메인과 Nginx, HTTPS 구성

- 상태: 승인
- spec: `docs/spec/262-domain-nginx-https.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `SecurityConfig`의 CORS 허용 메서드에 `PUT`을 더한다 | `CorsConfigTest`: 사전 요청의 허용 메서드에 `PUT`이 있다 (AC-12). 141:AC-1 테스트의 기대 목록도 함께 바꾼다 |
| 2 | `ErrorCode`에 두 코드를 더하고, Nginx 설정의 오류 본문을 쓴다 | 단위 테스트: `infra/nginx/conf.d/default.conf`의 `return <상태> '<본문>'`을 모두 읽어, 넷(404, 413, 429, 503)의 상태와 본문이 `ApiResponse.error(코드)`의 JSON과 같다 (AC-8) |
| 3 | `server/infra/nginx/conf.d/default.conf`의 나머지를 쓰고, `compose.yaml`의 `nginx`에 폴더 마운트와 새 healthcheck를 넣는다 | 로컬에서 `nginx -t`와 healthy를 확인한다 |
| 4 | 로컬에서 운영 Compose로 `postgres`, `nginx`, 지금 코드의 `api` 이미지를 띄운다. 첫 마이그레이션(#268)이 없어 `api`에만 `SPRING_FLYWAY_ENABLED=false`, `SPRING_JPA_HIBERNATE_DDL_AUTO=create`를 준다. env 파일과 덮어쓰는 Compose 파일은 저장소 밖의 임시 폴더에 둔다. `edge` 네트워크의 임시 컨테이너에서 `curl`로 부른다. 60초를 넘기는 앱은 답하지 않는 임시 서버로 대신한다 | 로컬에서 실행으로 확인한다 (AC-1 ~ AC-7, AC-9 ~ AC-11, AC-16) |
| 5 | 런북을 고친다. 6단계 뒤에 "바깥 연결" 단계를 넣고 뒤의 단계 번호와 그 번호를 가리키는 곳을 고친다. "#262가 더한다"는 문장을 지운다. 평소 운영에 Nginx 설정 반영(`nginx -t` 뒤 `nginx -s reload`)을, 장애 대응에 Cloudflare 오류 1033과 503 JSON을 더한다 | [문서] AC-15 |
| 6 | 서버 기기의 시험 폴더에 `server/infra/`를 복사한다. 담당자가 `cloudflared.env`에 토큰을 넣은 뒤 `nginx`와 `cloudflared`를 띄운다 | 서버 기기와 인터넷에서 실행으로 확인한다 (AC-13, AC-14) |
| 7 | 시험 폴더와 로컬의 시험 컨테이너, 볼륨을 지운다 | 없음 (정리) |

실행으로 확인한 결과는 리뷰를 부르기 전에 일지에 적는다. `./gradlew build`는 커밋 전에 돌린다.

## 구조
새 서비스, DTO, 트랜잭션은 없다.

```
server/infra/
├── compose.yaml              nginx에 ./nginx/conf.d 마운트(읽기 전용), healthcheck
└── nginx/conf.d/default.conf
    ├── http: 접속 기록 형식, 실제 IP, 요청 종류를 고르는 map, 요청 제한 구역 셋
    ├── server 8080 (기본)            return 444
    ├── server 127.0.0.1:8081         healthcheck
    └── server api.ddadak.cloud:8080
        ├── /api/, = /actuator/health    앱으로 넘김
        ├── /                            404
        └── @not_found, @too_large, @too_many, @unavailable    오류 JSON
```

- 폴더를 마운트한다. 파일 하나를 마운트하면 `git checkout`이 파일을 새로 만들 때 컨테이너가 옛 파일을 계속 본다.
- 요청 제한은 `map`이 메서드와 경로로 구역 하나를 고른다. 나머지 구역의 키는 비어 세지 않는다. 구역 셋은 모두 `nodelay`다.
- 앱의 주소는 변수와 Docker의 DNS(`127.0.0.11`)로 찾는다. 이름을 설정에 바로 적으면 `api`가 없을 때 Nginx가 뜨지 않고, `api`를 새로 만들면 옛 주소로 보낸다.
- 앱의 502와 504는 `error_page 502 504 = @unavailable`로 넘기고, 그 안에서 `OPTIONS`는 204, 나머지는 503을 돌려준다. `=`이 없으면 상태가 502로 남고, `=503`이면 사전 요청의 204도 503이 된다.
- `proxy_intercept_errors`는 켜지 않는다. 켜면 앱의 404 본문이 Nginx의 것으로 바뀐다.
