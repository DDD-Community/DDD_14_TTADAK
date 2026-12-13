# Plan: 서버 Dockerfile

- 상태: 승인
- spec: `docs/spec/214-server-dockerfile.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `.dockerignore`를 만든다. `.gitignore`의 비밀 값 패턴(`.env`, `.env.*`, `*.pem`, `*.key` 등)과 빌드 결과, `.git`, 하네스와 문서(`.claude/`, `.review/`, `.explain/`, `docs/`)를 뺀다 | 실행으로 확인한다. 빌드 위치와 하위 폴더(`src/main/resources`, `config`)에 `.env`, `.env.local`, `*.pem`, `*.key`를 임시로 만들고, 빌드 컨텍스트를 복사하는 검사용 이미지로 그 파일이 넘어가지 않는지 본다 (AC-3). 확인한 뒤 임시 파일을 지운다 |
| 2 | `Dockerfile`을 만든다. 구조는 아래와 같다 | 실행으로 확인한다. `docker build`가 성공하고 이미지의 jar가 하나다 (AC-1). `local` 프로필과 로컬 DB 주소로 컨테이너를 띄워 `GET /actuator/health`가 200 `UP`이다 (AC-2). 컨테이너의 로그 시각을 `TZ=Asia/Seoul date`의 시각과 대어 KST인지 본다 (AC-4). `docker stop`이 종료 신호를 서버로 전하는지 로그의 종료 기록으로 본다 |
| 3 | `docs/architecture.md`의 "배포"에 컨테이너 이미지, 비밀 값을 넣지 않는 것을 적는다. `docs/project.md`의 "명령"에 이미지 빌드 명령을 더한다. 두 문서는 승인 ①의 문서 커밋에 함께 넣는다 | [문서] 두 문서의 문장이 spec과 같다 (AC-5) |

실행으로 확인한 결과는 일지에 적는다. Docker가 필요한 테스트를 `./gradlew test`에 넣지 않는다. 느리고, 이 티켓은 `src/`를 바꾸지 않는다.

## 구조
Java 클래스, 서비스, DTO, 트랜잭션은 없다.

- 빌드 단계(`bellsoft/liberica-openjdk-debian:25`): Gradle 래퍼와 빌드 설정(`gradlew`, `gradle/`, `settings.gradle.kts`, `build.gradle.kts`)을 먼저 복사해 의존성을 받는다. 그다음 `config/`와 `src/main/`을 복사해 `./gradlew bootJar`를 실행한다. 소스만 바뀌면 의존성 층은 다시 받지 않는다.
- 실행 단계(`bellsoft/liberica-openjre-debian:25`): 일반 사용자 `ttadak`을 만들고 `bootJar`를 `app.jar`로 복사한다. 서비스 포트 8080을 `EXPOSE`한다. `HEALTHCHECK`와 `curl` 설치는 없다.
- `ENTRYPOINT`는 `["java", "-jar", "/app/app.jar"]` 형식이다. 셸을 거치지 않아 JVM이 PID 1로 종료 신호를 직접 받는다.
