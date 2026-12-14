# Spec: 배포 워크플로 추가

- 상태: 승인
- 관련: 티켓 #264, 에픽 #212, ADR-0016(운영 환경과 배포)의 "배포", `docs/architecture.md`의 "배포"

## 목표
`main`에 앱의 변경이 병합되면 GitHub Actions가 arm64 이미지를 빌드해 커밋 SHA 태그로 GHCR에 올린다. 서버 기기의 배포 스크립트(#263)는 이 워크플로의 마지막 성공 실행의 SHA로 새 버전을 안다.

## 범위
- 할 것:
  - 워크플로 `.github/workflows/server-cd.yml`을 더한다. #263의 주기적인 확인은 이 파일 이름으로 `main`의 마지막 성공 실행을 묻는다.
  - 워크플로는 GitHub의 ARM 러너(`ubuntu-24.04-arm`)에서 `server/Dockerfile`로 `linux/arm64` 이미지를 빌드하고, `ghcr.io/ddd-community/ttadak-server:<커밋 SHA 40자>`로 올린다. 태그는 이 하나다.
  - 워크플로는 `main`의 push에서 아래 경로가 바뀔 때만 돈다. `server/src/main/`, `server/build.gradle.kts`, `server/settings.gradle.kts`, `server/gradle/`, `server/gradlew`, `server/config/`(이미지 빌드가 쓰는 포맷 설정), `server/Dockerfile`, `server/.dockerignore`, 이 워크플로 파일.
  - 워크플로의 권한은 `contents: read`와 `packages: write`다(ADR-0016). 워크플로는 GitHub Secrets를 읽지 않는다.
  - 워크플로의 작업은 GitHub 환경 `server-production`을 쓴다. `server-production` 환경은 `main` 브랜치만 쓸 수 있게 설정한다.
  - 이미지에 저장소를 가리키는 라벨(`org.opencontainers.image.source`)을 붙인다. GHCR이 패키지를 저장소에 연결한다.
  - 병합 뒤에 사람(저장소 관리자 `kwakseobang`)이 한다: 첫 빌드가 성공했는지 보고, GHCR 패키지의 이미지에 비밀 값이 없는지 확인한 뒤 패키지를 공개로 바꾼다. 공개는 되돌릴 수 없다. 조직 설정이 공개를 막으면 운영진에게 부탁한다.
- 안 할 것:
  - 워크플로에서 테스트와 검사를 다시 돌리지 않는다. 병합 전에 PR의 `server` 워크플로가 돌고, 병합은 최신 `main`을 반영한 PR만 한다.
  - 빌드 캐시를 쓰지 않는다. 빌드마다 의존성을 새로 받는다.
  - 이미지를 받아 띄우는 일. #263의 일이다.
  - 실행이 겹칠 때의 처리(`concurrency`). 병합 둘이 잇달아 오면 실행 둘이 따로 돌고 각자 이미지를 올린다. #263은 나중에 만든 성공 실행의 SHA를 쓴다.
  - 손으로 실행하는 트리거(`workflow_dispatch`). 실패한 실행은 GitHub 화면의 다시 실행으로 돌린다.
  - 이미지 서명과 SBOM.
- 먼저 필요: 없음.

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | [문서] 워크플로의 트리거 | `main`의 push만 받고, 경로는 "할 것"의 목록이다. `pull_request`와 다른 트리거가 없다 |
| AC-2 | [문서] 워크플로의 권한과 비밀 값 | 권한은 `contents: read`, `packages: write` 둘이다. `secrets.`를 읽는 곳이 없고, GHCR 로그인은 `GITHUB_TOKEN`으로 한다 |
| AC-3 | [문서] 워크플로의 빌드 | ARM 러너에서 `server/`를 빌드 위치로 `linux/arm64` 이미지를 만들고, 태그는 `ghcr.io/ddd-community/ttadak-server:${{ github.sha }}` 하나다. `latest` 태그가 없다 |
| AC-4 | 워크플로 파일을 actionlint로 검사한다 | 지적이 없다 |
| AC-5 | 같은 Dockerfile로 이 기기(Apple Silicon)에서 arm64 이미지를 빌드한다 | 빌드가 성공한다. 이미지의 `/app`에는 jar 하나만 있고, jar의 설정 파일에는 저장소에 이미 공개된 `local` 프로필의 개발용 값 말고 비밀 값이 없다 |
| AC-6 | GitHub 환경 `server-production`의 설정을 API로 읽는다 | 배포 브랜치 정책이 `main` 하나다 |

## API
없음.

## 데이터 변경
없음.

## 정해야 할 것
없음.
