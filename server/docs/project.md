# 프로젝트 설정

- 쓰는 사람은 이 파일에 값만 **반드시** 적어야 한다. 흐름과 규칙의 위치는 `docs/guide/`다.
- 빈 값이 필요해지면, AI는 사람에게 **반드시** 물어야 한다.
- AI는 답을 받은 값을 이 파일에 **반드시** 채워야 한다.

## 기획
- 위치: 같은 저장소의 `wiki/docs/policy/` (사이트: https://ddd-community.github.io/DDD_14_TTADAK/)
- 읽는 법: `git fetch origin` 뒤에 `origin/main`의 파일을 읽는다 (예: `git show origin/main:wiki/docs/policy/session-split.md`). 정책의 상태(확정, 검토 중, 미결정)는 문서의 "정책 번호 목록"과 상태 표에서 번호마다 본다. 결정의 이유는 `wiki/docs/decisions/`에 있다. 화면의 기준은 Figma다.
- 참조 방식: 정책 번호와 이름 (예: SEC-16 회차 분량, LOG-504)

## 티켓
- 도구: GitHub Issues (`DDD-Community/DDD_14_TTADAK`). 서버 이슈는 `server` 라벨의 이슈다. 에픽은 `epic` 라벨의 상위 이슈, 티켓은 그 하위 이슈다(모음 티켓은 에픽에 넣지 않는다). 마일스톤은 에픽에 쓰지 않는다.
- 조회·등록 방법: `gh issue list --label server`, `gh issue view`. 에픽은 `gh issue create --label server --label epic`, 티켓은 `gh issue create --parent {에픽 번호} --label server --label ticket`. 담당자는 `--assignee`로 지정한다. 양식은 `../.github/ISSUE_TEMPLATE/task.md`다.
- PR과 연결하는 방법: PR 본문의 `Closes #{티켓 번호}`
- 완료 처리 방법: 티켓은 PR이 병합되면 자동. 에픽은 하위 티켓이 모두 끝난 뒤 닫는다.
- 라벨: `server`, `epic`, `ticket`
- 모음 티켓: 제목이 `chore: 하네스 개선 모음`이고 `server` 라벨이 있는 열린 티켓 (둘 이상이면 번호가 가장 큰 것). 새로 만들 때는 `gh issue create --label server --label ticket --title 'chore: 하네스 개선 모음'`

## 명령
- 빌드: `./gradlew bootJar`
- 테스트: `./gradlew test`
- 전체 검사: `./gradlew build` (컴파일, 테스트와 구조 검사, 포맷 검사, jar)
- 포맷: `./gradlew spotlessApply`
- 로컬 DB: `docker compose up -d`
- 이미지 빌드: `docker build -t ttadak-server .`

## Git
- 기본 브랜치: main
- 브랜치 이름: `종류/번호-요약` (예: `feat/12-section-split`). 브랜치의 종류: feat, fix, chore, docs, refactor, test
- 커밋·PR 제목: `종류(server): 한국어 요약` (예: `feat(server): 회차 나누기 추가`)
- 종류: feat, fix, chore, docs, refactor, test, style, perf, ci, build, revert
- 병합 방식: Squash
- 병합 전 리뷰: 작성자가 아닌 1명
- 리뷰어 지정: 상대 서버 개발자 (`kwakseobang`, `yezanee` 중 작성자가 아닌 사람)
- PR 템플릿: `../.github/pull_request_template.md`
- PR 라벨: `server`와 제목의 종류에 맞는 라벨 하나 (예: `💫 feat`)
- PR 담당자: PR을 만든 계정
- PR을 Draft로 만들기: 아니오

## 협업
- 승인 ①②: 티켓 담당자
- 일지 파일: `docs/journal/YYYY-MM-DD-작성자.md` (작성자는 GitHub 아이디)
- 분담 (위키의 영역): `yezanee`는 1 자료 넣기, 3 필사. `kwakseobang`은 2 회차, 4 퀴즈·홈·계정
- 프론트와 병렬 개발: 예
- API 계약: `docs/api/openapi.yml`. 범위는 에픽마다
