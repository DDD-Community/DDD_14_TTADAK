# 작업 일지 — 2026-12-14

## #256 조정한 회차의 확정 거절 조건 수정
- 한 일: 확정할 때 글에 없는 키워드를 빼고, 남는 것이 없으면 첫 낱말을 저장하게 했다. 600~1,800자 검사를 뺐다. 승인 ②를 받고 PR을 만든다.
- 사람이 정한 것:
  - 받은 키워드의 개수(3개 이하)와 길이(1~12자)를 글에서 찾기 전에 검사한다. 값은 위키 SEC-22다. 글에 없는 4번째 키워드와 13자 키워드는 거절한다.
- AI가 정한 것:
  - AC-4를 바꾼 뒤 어긋난 AC-1, AC-2의 문장에 개수와 길이 조건을 넣었고, 담당자가 승인 ②에서 승인했다.
- 막혔거나 교정받은 것:
  - 리뷰가 긴 키워드 하나가 요청을 약 57초 붙잡는 문제를 찾았다(수용 기준의 순서를 정할 때 AI가 놓쳤다).
  - AI가 상한을 20개, 100자로 새로 제안했고, 담당자가 위키에 값이 있다고 알려 줬다. 2026-12-10 일지의 "기획에 이미 정한 것이 있는데 새로 만들었다"와 비슷하다.
  - 커밋할 때 `lefthook`이 PATH에 없어 git 훅이 실행되지 않았다. 커밋 메시지 검사는 따로 돌렸다.
- 남은 일:
  - PR 리뷰를 받는다.
  - 프론트에 확정 검사가 바뀐 것을 알리고, PM에게 SEC-25와 SEC-28이 이 티켓에서 어떻게 정해졌는지 알린다.

## #245 운영 DB의 마이그레이션 계정 분리와 인증서 확인
- 한 일:
  - spec과 plan 승인(승인 ①), 운영 설정·Dockerfile·`.env.example` 구현, AI 리뷰, 승인 ②, 커밋 정리.
  - 실행 확인(plan 3, 4. Docker 29.8.2):
    - AC-3: `docker build` 성공. 컨테이너 안에서 `whoami`는 `ttadak`이고, `/app`에는 `app.jar`와 `rds-global-bundle.pem`(644) 두 파일이 있다. 묶음의 인증서는 114개이고 SHA-256은 plan의 값과 같다.
    - AC-4: 체크섬 첫 글자를 바꾼 Dockerfile 사본으로 `docker build --no-cache`를 돌리면 `digest mismatch`로 실패한다. 원본 Dockerfile은 바꾸지 않았다.
    - AC-5: `prod` 프로필, `DB_HOST=host.docker.internal`, `compose.yaml`의 DB 이름과 계정, 개발용 비밀 값으로 띄우면 `flywayInitializer`가 `The server does not support SSL.`로 실패한다. 서버는 기동하지 않고 종료 코드는 1이다.
- 사람이 정한 것:
  - 리뷰의 차단 1건: `architecture.md`의 계정 요구 한 문장을 Flyway 요구, 연결 풀 요구, 앱 계정 권한의 설명 세 문장으로 나눈다.
  - 커밋은 문서, 이미지(Dockerfile), 설정(yml·테스트·`.env.example`), 일지 순서로 둔다.
  - PR #246이 병합되기 전에 이 티켓의 PR을 만든다(앞서 정한 "병합된 뒤에 올린다"를 바꿨다).
- AI가 정한 것:
  - `.env.example`의 앱 계정 설명을 ADR-0016의 말("만들거나 바꾸거나 지우는 권한")로 맞췄다.
  - `Dockerfile`에 `# syntax=docker/dockerfile:1`을 넣지 않았다. 넣으면 빌드마다 Docker Hub에서 프런트엔드 이미지를 받는다. 러너에서 `ADD --checksum`이 실패하면 그때 넣는다.
- 막혔거나 교정받은 것:
  - 커밋할 때 `lefthook`이 PATH에 없어 커밋 훅이 돌지 않았다. `./gradlew build`로 포맷과 테스트를 확인했다.
- 남은 일:
  - PR 리뷰를 받는다.
  - PR #246이 먼저 병합되면 main을 merge해 `architecture.md` "배포" 절의 충돌을 확인한다.
  - 배포 러너의 Docker에서 `ADD --checksum`(URL)과 `--chmod`가 동작하는지 첫 이미지 빌드 때 확인한다.
  - 실제 RDS 접속은 첫 배포 때 확인한다.
  - 설명 문서(https://claude.ai/artifact/5K5ZKWgHANJdevGwHngZCq)를 claude.ai의 Share에서 공개로 바꾼다.
## #258 AI가 제안하기 전에 기획을 확인하는 규칙 추가
- 한 일: `docs/guide/collaboration.md`에 "제안하기 전" 절을 더했다. 승인 ②를 받고 PR을 만든다.
- 사람이 정한 것:
  - 같은 파일을 고치는 PR #246(#244)이 열려 있지만, 다른 절이라 기다리지 않고 시작한다.
- AI가 정한 것:
  - 문서 한 줄이고 ADR과 domain을 바꾸지 않아 승인 ①을 건너뛰었다. #190과 같다.
  - 규칙을 "AI가 하면 안 되는 것" 절에 넣지 않고 새 절로 만들었다. 그 절은 금지만 모으고, 이 규칙은 해야 할 절차다.
- 막혔거나 교정받은 것:
  - 커밋할 때 `lefthook`이 PATH에 없어 git 훅이 돌지 않았다. 커밋 메시지 검사는 `client/scripts/check-commit-msg.mjs`로 직접 돌렸다. 2026-12-09부터 같은 일이 반복된다.
- 남은 일:
  - PR 리뷰를 받는다.
  - 리뷰어가 남긴 확인 필요: 이 규칙을 `docs/guide/documents.md`의 "기획 (위키)" 절로 옮길지, 검색 대상에 ADR을 넣을지.
