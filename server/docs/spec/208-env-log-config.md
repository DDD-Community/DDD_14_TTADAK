# Spec: 환경별 로그 설정 추가

- 상태: 승인
- 관련: ADR-0007 오류 응답, `.claude/rules/conventions.md`의 "로그"와 "로그 형식", #126 요청 식별자, #141 CORS

## 목표
운영에서 오류가 나면 서버 개발자가 `traceId`로 로그를 찾는다. 서버는 로그를 표준 출력(stdout)에 평문으로 내고, 컨테이너의 로그 드라이버가 CloudWatch Logs로 보낸다(2026-12-12 사용자 결정). QA와 UT에서 오류 응답을 받은 사람이 응답 헤더의 `traceId`를 알려 주면, 서버 개발자는 그 값으로 로그를 찾는다.

| 용어 | 뜻 |
|---|---|
| 요청 식별자 (`traceId`) | 서버가 요청마다 만드는 값. 응답 헤더 `X-Trace-Id`와 로그 줄에 있다(#126) |

## 범위
- 할 것:
  - 프로필마다 로그 설정 파일 두기: `logback-local.xml`, `logback-prod.xml`. RandSome-back처럼 파일이 프로필 하나를 맡는다(2026-12-12 사용자 결정). 각 프로필의 `application-local.yml`과 `application-prod.yml`이 `logging.config`로 자기 파일을 가리킨다. test 프로필은 `application-test.yml`의 `logging.config`로 `logback-local.xml`을 쓴다
  - prod의 로그를 INFO 수준, 색 코드 없음, 줄마다 `traceId`로 맞추기
  - prod의 콘솔 로그 문자 집합을 UTF-8로 두기. 컨테이너의 로케일이 POSIX이면 한글 로그가 깨질 수 있다(2026-12-12 사용자 결정)
  - 로그 한 줄의 형식을 RandSome-back의 평문 패턴으로 바꾸기. local과 prod가 같은 모양의 줄을 낸다. prod는 색 변환어(`%clr`)를 쓰지 않는다(2026-12-12 사용자 결정). 예: `2026-12-12 10:00:01.123 [ INFO] [3f9a1c0b2d4e5f60] [http-nio-8080-exec-1] c.t.s.l.RequestLogFilter - [HTTP] GET /api/materials → 200 (12ms)`
  - prod에서 `org.springframework`의 로그 수준을 WARN으로 두기. 서버를 시작할 때 Spring이 INFO로 남기는 줄을 줄인다(2026-12-12 사용자 결정)
  - prod에서 `com.ttadak`의 로그 수준을 INFO로 두기. 나중에 루트를 올려도 우리 코드의 로그(요청 로그 등)가 남게 한다(2026-12-12 사용자 결정)
  - local의 로그 수준(`com.ttadak` DEBUG, `org.hibernate.SQL` DEBUG, `org.hibernate.orm.jdbc.bind` TRACE)을 `application-local.yml`에서 `logback-local.xml`로 옮기기. 수준은 지금과 같다
  - 오류 코드의 HTTP 상태와 로그 수준이 맞는지 확인하는 테스트 더하기. 5xx는 ERROR, 4xx는 ERROR가 아니다. 지금 값은 이미 맞다
  - CORS 허용 출처의 응답에서 프론트의 코드가 `X-Trace-Id`를 읽게 노출하기
  - 로그에 원문(자료의 글)과 비밀 값(JWT 비밀 값)이 없는지 E2E 테스트로 확인하기
  - 로그에 파일 이름이 남지 않게 하기. 지금은 글 뽑기가 예외로 끝나면 비동기 예외 처리기가 메서드의 인자를 그대로 남겨 파일 이름이 INFO 이상의 로그에 찍히고, `MaterialFile.format()`의 버그 메시지에도 파일 이름이 있다. 개인정보를 로그에 남기지 않는 규칙(`.claude/rules/conventions.md`의 "로그")을 따른다(2026-12-12 사용자 결정)
  - `docs/architecture.md`의 "배포"에 로그를 표준 출력의 평문으로 낸다는 요구 적기
- 안 할 것:
  - `logback-spring.xml`과 `<springProfile>` 분기. 프로필마다 파일을 둔다(2026-12-12 사용자 결정)
  - `logback-dev.xml`. 이 서버에는 dev 프로필이 없다
  - `MaterialExtractor`의 버그 메시지(`fileName=`). 글을 뽑을 곳이 없는 형식이 생기는 버그일 때만 닿는 분기라 평소에는 파일 이름이 로그에 찍히지 않는다. 병합한 spec 129의 AC-4와도 부딪혀 하지 않는다(2026-12-12 사용자 결정)
  - 로그 드라이버, 스택 트레이스를 한 건으로 묶는 멀티라인 설정, CloudWatch 로그 그룹의 보관 기간(30일), 헬스 체크, 오류 알림. 배포 쪽의 일이다. 오류 알림은 UT 전에는 하지 않는다(2026-12-12 사용자 결정)
  - JSON 형식의 로그. 평문을 유지한다
  - RandSome-back의 Sentry와 `org.springframework`, `com.ttadak` 밖의 패키지별 로그 수준(`org.hibernate.SQL`의 WARN 등)
  - 오류 응답의 본문에 `traceId` 필드 더하기. 응답 계약(`docs/api/openapi.yml`)이 바뀌어 프론트와 먼저 맞춰야 한다. 응답 헤더로 알 수 있어 하지 않는다
  - API 키가 로그에 없는지의 확인. 이 브랜치에는 API 키를 읽는 코드가 없다. AI 연동(#145)의 PR이 병합되면 그 티켓이 확인한다
  - 설정 클래스(`JwtProperties` 등)의 문자열 표현에서 비밀 값 가리기. 코드가 이 객체를 로그에 남기지 않는다
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | `logback-prod.xml`을 읽는다 | 루트 로그 수준이 INFO다 |
| AC-2 | `logback-prod.xml`로 로그 한 줄을 낸다 | 줄에 색 코드가 없고 콘솔 로그의 문자 집합이 UTF-8이다 |
| AC-3 | `logback-prod.xml`과 `logback-local.xml`로 같은 로그 이벤트를 낸다 | 두 줄이 같고, 날짜, 수준, `traceId`, 스레드, 로거, 메시지의 순서다. 요청 밖의 이벤트는 `traceId` 자리에 `SYSTEM`이 나온다 |
| AC-4 | `logback-local.xml`을 읽는다 | `com.ttadak`와 `org.hibernate.SQL`의 로그 수준이 DEBUG이고 `org.hibernate.orm.jdbc.bind`가 TRACE이며, 패턴이 색 변환어(`%clr`)를 쓴다. 수준과 색은 지금과 같다 |
| AC-5 | 모든 오류 코드를 본다 | HTTP 상태가 5xx인 코드의 로그 수준은 ERROR다. 4xx인 코드의 로그 수준은 ERROR가 아니다 |
| AC-6 | 허용한 출처가 액세스 토큰을 붙여 요청한다 | 응답의 `Access-Control-Expose-Headers`에 `X-Trace-Id`가 있다 |
| AC-7 | 허용한 출처가 액세스 토큰 없이 인증이 필요한 API를 부른다 | 401 응답의 `Access-Control-Expose-Headers`에 `X-Trace-Id`가 있다 |
| AC-8 | 자료를 올려 나누고 확정하는 여정이 끝난다 | 서버의 로그 출력에 자료의 글이 없다 |
| AC-9 | 로그인하고 로그아웃한다 | 서버의 로그 출력에 JWT 비밀 값이 없다 |
| AC-10 | 비동기 작업에서 올린 파일(`MaterialFile`)을 인자로 받은 메서드의 예외가 빠져나온다 | 비동기 예외 처리기의 로그에 파일 이름이 없다 |
| AC-11 | 형식을 검사하지 않은 파일에서 형식을 읽는다 | 던진 예외의 메시지에 파일 이름이 없다 |
| AC-12 | [문서] `docs/architecture.md`의 "배포" | 서버가 로그를 표준 출력에 평문으로 낸다는 요구가 있고, 로그의 수집과 보관이 배포 환경의 일이라고 적혀 있다 |
| AC-13 | local 프로필과 prod 프로필의 설정을 읽는다 | `logging.config`가 그 프로필의 파일(`classpath:logback-local.xml`, `classpath:logback-prod.xml`)이다 |
| AC-14 | `logback-prod.xml`을 읽는다 | `org.springframework`의 로그 수준이 WARN이다 |
| AC-15 | `logback-prod.xml`을 읽는다 | `com.ttadak`의 로그 수준이 INFO다 |

AC-5의 5xx와 4xx 응답이 남기는 로그 수준은 `GlobalExceptionHandlerLogTest`가 이미 확인한다.

## API
새 경로, 요청값, 응답값은 없다. CORS로 허용한 출처의 응답에 헤더 하나가 더해진다.

```
Access-Control-Expose-Headers: X-Trace-Id
```

`docs/api/openapi.yml`의 `info.description`에 `X-Trace-Id`를 더한다. 프론트가 나중에 쓸 때 계약에서 찾게 한다(2026-12-12 사용자 결정). PR 본문에도 알린다.
