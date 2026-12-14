# Plan: 운영 DB의 마이그레이션 계정 분리와 인증서 확인

- 상태: 승인
- spec: `docs/spec/245-prod-db-account-ssl.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `application-prod.yml`의 `spring.datasource.url`을 `jdbc:postgresql://${DB_HOST}:5432/${DB_NAME}?sslmode=${DB_SSL_MODE:verify-full}&sslrootcert=/app/rds-global-bundle.pem`으로 바꾼다 | `ProfileConfigTest`에서 운영 설정의 주소가 위 값이고, 연결 풀의 계정이 `${DB_USERNAME}`, `${DB_PASSWORD}`다 (AC-1) |
| 2 | `application-prod.yml`에 `spring.flyway.user: ${DB_MIGRATION_USERNAME}`, `spring.flyway.password: ${DB_MIGRATION_PASSWORD}`를 더한다. `spring.flyway.url`은 두지 않는다 | `ProfileConfigTest`에서 Flyway의 계정이 위 값이고 `spring.flyway.url`이 없다 (AC-2) |
| 3 | `Dockerfile`의 실행 단계에서 `ADD --checksum=sha256:<값> --chmod=644`로 `https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem`을 `/app/rds-global-bundle.pem`에 받는다 | 실행으로 확인한다. `docker build`가 성공하고, 컨테이너 안에서 `ttadak` 사용자로 파일을 읽어 인증서 수를 센다 (AC-3). 이미지의 `/app` 아래 파일이 `app.jar`와 묶음 둘이다 (AC-3). 체크섬 한 글자를 바꾸면 빌드가 실패하는지 본 뒤 되돌린다 (AC-4) |
| 4 | 3의 이미지를 `prod` 프로필과 개발용 비밀 값으로, TLS를 받지 않는 임시 PostgreSQL 18 컨테이너에 붙여 띄운다. 로컬 개발 DB는 쓰지 않는다 | 실행으로 확인한다. `DB_SSL_MODE`가 없으면 Flyway의 연결이 SSL 문제로 실패하고 서버가 기동하지 않는다 (AC-5). `disable`이면 Flyway가 접속한다. 첫 마이그레이션이 없어(#268) 기동의 성공까지는 보지 않는다 (AC-8). 빈 값이면 기동하지 않는다 |
| 5 | `.env.example`의 `DB_URL`을 `DB_HOST`, `DB_NAME`으로 바꾸고 `DB_MIGRATION_USERNAME`, `DB_MIGRATION_PASSWORD`를 더한다. `DB_SSL_MODE`는 주석 줄로 두고 접속 값의 예를 적는다. `docs/architecture.md`의 "배포"에 계정 분리와 연결의 확인 수준을 적는다. `architecture.md`는 승인 ①의 문서 커밋에 함께 넣는다 | [문서] AC-6, AC-7 |

실행으로 확인한 결과는 일지에 적는다. Docker가 필요한 확인을 `./gradlew test`에 넣지 않는다(#214와 같다).

## 구조
Java 클래스, 서비스, DTO, 트랜잭션은 없다.

- 체크섬은 2026-12-14에 받은 묶음의 SHA-256 `90a6f1a7978a1b1b096dca6c57511ca48d3b8cf052f8e704baf358f34ea2f21b`(인증서 114개)다.
- `ADD`로 URL에서 받은 파일은 권한이 600이라 `--chmod=644`로 `ttadak` 사용자가 읽게 한다.
- 인증서 묶음은 Git에 넣지 않는다. `.gitignore`와 `.dockerignore`가 `*.pem`을 막는다.
