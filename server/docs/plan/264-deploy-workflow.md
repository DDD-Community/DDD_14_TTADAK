# Plan: 배포 워크플로 추가

- 상태: 승인
- spec: `docs/spec/264-deploy-workflow.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `.github/workflows/server-cd.yml`을 쓴다. `on.push`(`branches: [main]`, spec의 경로), `permissions`(`contents: read`, `packages: write`), 작업 하나(`runs-on: ubuntu-24.04-arm`, `environment: server-production`). 단계는 `actions/checkout`, `docker/login-action`(`ghcr.io`, `github.actor`, `GITHUB_TOKEN`), `docker/setup-buildx-action`, `docker/build-push-action`(`context: server`, `platforms: linux/arm64`, `push: true`, 태그 하나, 소스 라벨)이다. 액션 버전은 다른 워크플로처럼 메이저 태그로 적는다 | [문서] AC-1, AC-2, AC-3 |
| 2 | `rhysd/actionlint` 이미지로 워크플로를 검사한다 | 실행으로 확인한다. 지적이 없다 (AC-4) |
| 3 | `docker build --platform linux/arm64 -t ttadak-server:264-check server`로 이미지를 만들고 안을 본다 | 실행으로 확인한다. `/app`의 파일 목록, jar 안의 `application*.yml`에서 `${...}` 밖의 값, `docker history`에 비밀 값이 없다 (AC-5). 확인 뒤 이미지를 지운다 |
| 4 | 사람의 확인을 받고 `gh api`로 `server-production` 환경을 만들고 배포 브랜치 정책을 `main` 하나로 둔다 | 실행으로 확인한다. `gh api repos/DDD-Community/DDD_14_TTADAK/environments/server-production`과 `.../deployment-branch-policies`가 `main` 하나다 (AC-6) |
| 5 | PR 본문에 병합 뒤 할 일(첫 빌드 확인, 패키지의 비밀 값 확인, 공개 전환)을 체크 목록으로 적는다 | 없음 (병합 뒤의 일) |

실행으로 확인한 결과는 일지에 적는다. 워크플로는 PR에서 돌지 않아, 실제 실행은 병합 뒤 첫 빌드에서 본다.

## 구조
Java 클래스, 서비스, DTO, 트랜잭션은 없다.

- #263의 주기적인 확인은 `GET /repos/DDD-Community/DDD_14_TTADAK/actions/workflows/server-cd.yml/runs?branch=main&status=success&per_page=1`의 `head_sha`를 쓴다. 워크플로 파일의 이름을 바꾸면 #263도 함께 바꾼다.
- 이 PR은 `.github/`의 워크플로와 이 티켓의 문서(spec, plan, ADR-0016)만 담는다(`docs/guide/collaboration.md`의 "Git").
