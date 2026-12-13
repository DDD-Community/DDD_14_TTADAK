# Spec: 서버 Dockerfile

- 상태: 승인
- 관련: 티켓 #214, 에픽 #212, `docs/spec/213-health-check.md`, `docs/architecture.md`의 "배포"

## 목표
서버를 컨테이너 이미지로 만들어 운영 환경에 올릴 수 있게 한다. 이미지는 `bootJar` 하나를 실행한다. 이미지에는 비밀 값을 넣지 않는다. 프로필과 비밀 값은 컨테이너를 띄울 때 환경 변수로 받는다.

## 범위
- 할 것:
  - `server/`에 `Dockerfile`을 만든다. 빌드 단계는 Java 25 JDK에서 `./gradlew bootJar`를 실행한다. 실행 단계는 Java 25 JRE에서 `bootJar` 하나를 실행한다.
  - 실행 단계는 root가 아닌 사용자로 서버를 실행한다.
  - 컨테이너를 멈추면 종료 신호를 서버(JVM)가 직접 받는다. 그래서 #213의 우아한 종료(`graceful`)가 컨테이너 중지에도 동작한다.
  - `server/`에 `.dockerignore`를 만든다. 비밀 값 파일과 빌드에 필요 없는 파일을 이미지 빌드에 넘기지 않는다.
  - `docs/architecture.md`의 "배포"에 위 내용을 맞춘다.
  - `docs/project.md`의 "명령"에 이미지 빌드 명령을 더한다.
- 안 할 것:
  - 이미지를 올릴 곳(레지스트리)과 배포 워크플로. Terraform 뼈대가 나온 뒤 별도 티켓이 맡는다.
  - 운영(`prod`) 프로필의 기동 확인. Flyway 첫 마이그레이션이 생긴 뒤에 한다.
  - 컨테이너의 시간대(`TZ`) 설정. 서버가 시작할 때 코드(`TtadakApplication`)에서 `Asia/Seoul`로 맞추는 한 곳만 쓴다.
  - 이미지에 프로필 기본값을 넣는 일. 프로필은 `SPRING_PROFILES_ACTIVE`로 컨테이너를 띄울 때 정한다.
  - `compose.yaml`에 서버 서비스를 더하는 일. 로컬 개발은 `./gradlew bootRun`을 쓴다.
  - JVM 메모리 옵션의 조정, 이미지 취약점 검사, 여러 CPU 구조(멀티 아키텍처)의 빌드. 정하지 않았다.
  - CI에서 이미지를 빌드하는 일.
  - 이미지에 `HEALTHCHECK`를 넣는 일. 서버의 상태를 확인하는 곳과 알림은 배포 환경에서 정한다(2026-12-12 사용자 결정). 서버는 #213의 헬스 경로를 그대로 연다.
- 먼저 필요: #213 (병합함)

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | `server/`에서 `docker build`를 실행한다 | 이미지가 만들어진다. 이미지에서 실행하는 jar는 `bootJar` 하나다 |
| AC-2 | `SPRING_PROFILES_ACTIVE=local`과 로컬 DB(`compose.yaml`의 PostgreSQL) 주소로 컨테이너를 띄운다 | 서버가 기동하고 `GET /actuator/health`가 200과 `UP`을 돌려준다 |
| AC-3 | 빌드 위치와 그 하위 폴더(`src/main/resources` 등)에 `.env`, `.env.local`, `*.pem`, `*.key`가 있다 | 만들어진 이미지에 그 파일이 없다 |
| AC-4 | AC-2의 컨테이너가 로그를 남긴다. 컨테이너 운영체제의 시간대는 UTC다 | 로그의 시각이 한국 시간(KST)이다 |
| AC-5 | [문서] `docs/architecture.md`의 "배포" | 컨테이너 이미지, 비밀 값을 넣지 않는 것이 이 spec과 같다 |

## 정해야 할 것
없음.
