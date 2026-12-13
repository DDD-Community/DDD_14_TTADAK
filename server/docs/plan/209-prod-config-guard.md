# Plan: 운영 실행 시 위험한 설정의 거절과 환경 변수 예시

- 상태: 승인
- spec: `docs/spec/209-prod-config-guard.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `JwtProperties`의 compact 생성자에서 비밀 값의 길이를 확인한다. 32바이트(UTF-8) 미만이면 `IllegalStateException`을 던진다 | 단위 테스트: 비밀 값 31바이트는 거절되고 32바이트는 받는다 (AC-3, AC-4). 한글 11자(33바이트)처럼 글자 수와 바이트 수가 다른 값 하나로 바이트 기준임을 확인한다 |
| 2 | `application.yml`에서 `spring.profiles.active: local`을 지운다. `build.gradle.kts`의 `bootRun`이 환경 변수 `SPRING_PROFILES_ACTIVE`가 없으면 `local`로 실행한다 | 설정 파일 테스트: `application.yml`을 읽어 `spring.profiles.active`가 없고, `ttadak.auth.jwt.secret`이 기본값 없는 `${JWT_SECRET}`임을 확인한다 (AC-1). `bootRun`의 기본값은 실행으로 확인하고 일지에 적는다 |
| 3 | `application-prod.yml`에 `springdoc.api-docs.enabled: false`를 더한다 | 설정 파일 테스트: `application-prod.yml`을 읽어 `springdoc.api-docs.enabled`가 `false`다 (AC-2). `prod` 프로필의 응답은 실행으로 확인하고 일지에 적는다 |
| 4 | `server/.env.example`을 더한다 | [문서] `application*.yml`의 `${NAME}`과 `@ConfigurationProperties`로 받는 환경 변수의 이름이 모두 있다 (AC-5) |

## 구조
서비스, 구현 계층, DTO, 트랜잭션은 없다.

- `JwtProperties`(`shared/security`): 기존 record의 compact 생성자에 길이 확인을 더한다. `GoogleProperties`의 클라이언트 ID 확인과 같은 모양이다. 최소 길이 32는 이 클래스의 상수다.
- 설정 파일 테스트는 `shared/config`에 둔다. 설정 파일을 `YamlPropertySourceLoader`로 읽어 값을 확인한다. Spring 컨텍스트와 DB를 쓰지 않는다.
- `.env.example`의 이름은 아래와 같다. `SPRING_PROFILES_ACTIVE`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `GOOGLE_CLIENT_ID`, `TTADAK_CORS_ALLOWED_ORIGINS`.
