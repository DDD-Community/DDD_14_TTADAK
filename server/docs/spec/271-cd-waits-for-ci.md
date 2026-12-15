# Spec: 서버 배포 전에 검사 성공 기다리기

- 상태: 승인
- 관련: 티켓 #271, 에픽 #212, ADR-0016(운영 환경과 배포)의 "배포"

## 목표
`main`에 병합한 앱의 변경은 서버의 검사가 성공한 뒤에만 이미지가 된다. 서버 기기의 배포 스크립트(#263)는 검사에 실패한 커밋을 새 버전으로 보지 않는다.

## 범위
- 할 것:
  - 워크플로 `.github/workflows/server.yml`의 파일 이름과 `name`을 `server-ci`로 바꾼다.
  - `server-ci`는 `pull_request`와 `workflow_call`에서 돌고, `push`에서는 돌지 않는다.
  - `server-cd`가 `server-ci`를 불러 먼저 돌리고, 이미지 작업은 그 성공을 기다린다.
- 안 할 것:
  - `server-cd`의 파일 이름, 트리거, 빌드 경로는 바꾸지 않는다. #263이 파일 이름으로 마지막 성공 실행을 묻는다.
  - 검사의 내용(`./gradlew build`)은 바꾸지 않는다.
  - `server-cd`의 빌드 경로 밖만 바꾼 병합(문서, 테스트, `server/infra/`, `server-ci.yml`)은 `main`에서 검사하지 않는다. PR의 검사를 거치고, 합친 결과는 다음 앱 변경의 `server-cd`가 검사한다.
  - GitHub의 `main` 규칙에 필수 검사를 더하지 않는다. 검사에 실패한 PR의 병합은 지금처럼 GitHub가 막지 않는다.
- 먼저 필요: 없음.

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | [문서] `server-ci`의 트리거 | `pull_request`(경로는 `server/**`와 `.github/workflows/server-ci.yml`)와 `workflow_call`뿐이다. `server.yml`은 없다 |
| AC-2 | [문서] `server-cd`의 작업 순서 | `server-ci`를 부르는 작업이 있고, 이미지 작업은 `needs`로 그 작업을 기다린다. 앞 작업이 실패해도 돌게 하는 조건이 없다 |
| AC-3 | [문서] `server-cd`의 권한 | 검사 작업의 권한은 `contents: read` 하나다. `packages: write`와 `server-production` 환경은 이미지 작업만 쓴다 |
| AC-4 | 두 워크플로 파일을 actionlint로 검사한다 | 지적이 없다 |
| AC-5 | 이 티켓의 PR을 연다 | `server-ci`의 검사가 돌고 성공한다 |

## API
없음.

## 데이터 변경
없음.

## 정해야 할 것
없음.
