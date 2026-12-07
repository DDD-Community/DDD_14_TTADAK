# 작업 일지 — 2026-12-07

## #69 리뷰 화면 검사의 기준 브랜치를 바꿀 수 있게 한다
- 한 일:
  - `check_review.py`에 `--base <기준 브랜치>`를 더했다. 값이 없으면 `origin/main`이다. 값이 없거나 `-`로 시작하면 거절한다.
  - 스택 PR의 상황을 임시 git 저장소로 재현하는 테스트 6개를 스크립트 옆에 두었다(`test_check_review.py`).
  - `review-view.md`와 `code-review-data.md`에 스택 PR의 지정법을 적었다.
  - 리뷰용 diff(`review-and-report.md`)와 설명 범위(`explain-diff`)의 기준도 같은 규칙으로 고쳤다.
- 사람이 정한 것:
  - 리뷰용 diff의 기준은 새 티켓으로 나누지 않고 이 티켓에서 함께 고친다.
  - 새 Python 테스트는 CI에 붙이지 않는다.
- AI가 정한 것:
  - `fix:` 티켓이고 ADR과 domain을 바꾸지 않아 spec, plan, 승인 ①을 건너뛰고 티켓의 완료 조건을 수용 기준으로 삼았다.
  - 티켓의 "인자나 환경 변수" 중 인자만 구현했다.
- 막혔거나 교정받은 것:
  - 첫 리뷰어 응답의 근거 줄이 파일 길이를 넘어 화면 검사를 통과하지 못했다. 응답을 고치지 않고 리뷰어를 한 번 다시 불렀다.
  - spec이 없는 티켓은 `acceptance`가 빈 배열이어야 한다. 완료 조건의 판정은 보고의 `checks`에 적었다.
- 남은 일:
  - `pr.md`의 커밋 정리(`git merge-base origin/<기본 브랜치> HEAD`로 `reset --soft`)와 `rebase`가 스택 PR을 다루지 않는다. 새 티켓으로 만들지 정하지 않았다.
  - 티켓 본문의 작업 내용에 "리뷰용 diff 기준"이 없다. 본문을 고치려면 담당자의 확인이 필요하다.

## #75 가입에서 이메일 없는 ID 토큰 거절하기
- 한 일:
  - 이메일이 없거나 비어 있는 ID 토큰의 가입을 `MemberManager.signUp`이 401 `AUTH_INVALID_SOCIAL_TOKEN`으로 거절한다. 회원과 약관 동의는 저장하지 않는다.
  - `Member.signUp`이 이메일 없는 회원을 만들지 않고, `member.email`을 not null로 매핑했다(R-MEMBER-6).
  - `docs/domain/member.md`와 `docs/api/openapi.yml`에 이메일 필수를 적었다. `MemberControllerDocs`도 같은 문장으로 맞췄다.
- 사람이 정한 것:
  - 오류는 새 코드가 아니라 401 `AUTH_INVALID_SOCIAL_TOKEN`이다.
- AI가 정한 것:
  - 도메인의 거절은 null이면 `NullPointerException`, 빈 값과 공백이면 `IllegalArgumentException`이다.
  - 리뷰어가 제안한 `SocialIdentity.hasEmail()`은 인증 도메인의 record를 건드려 이 티켓에서 반영하지 않았다.
- 막혔거나 교정받은 것:
  - 리뷰어가 `Member.signUp`의 null 거절이 컨벤션의 `requireNonNull` 규칙과 다르다고 차단했다. 고쳤다.
  - 그 고침으로 리뷰어가 근거로 적은 테스트가 둘로 갈라져 보고 검사가 실패했다. 응답을 고치지 않고, 같은 이름의 매개변수화 테스트 하나로 합쳐 입력마다 기대 예외를 두었다.
- 남은 일:
  - 이미 회원인 계정이 이메일 없는 토큰으로 가입하면 409가 아니라 401이다. 닉네임과 약관 오류와 겹칠 때의 순서도 있다. 정하지 않았다.
  - AC-1의 "토큰이 저장되지 않는다"는 테스트가 없다. 이메일 없는 토큰을 만드는 fake가 없다.

## #42 가입한 회원이 Google 계정으로 로그인해 토큰 받기 (PR #60 추가분)
- 한 일:
  - 가입과 로그인이 로그인 계정으로 회원을 찾을 때 삭제 상태인 회원을 거르게 했다. spec에 AC-9(로그인), AC-10(가입)을 더하고 승인 ①을 다시 받았다.
  - 테스트 2개를 먼저 쓰고 실패를 확인한 뒤 구현했다. 전체 빌드가 통과했다(테스트 148개).
- 사람이 정한 것:
  - 삭제 상태인 회원 거르기는 탈퇴 티켓이 아니라 #60에서 한다. 유일 제약과 탈퇴 기능은 이번에 하지 않는다.
  - 승인 ②를 받아 PR #60의 브랜치에 새 커밋으로 push한다.
- AI가 정한 것:
  - 삭제 상태인 회원의 계정으로 가입하면 유일 제약에 걸려 409 `DEFAULT_CONFLICT`가 된다(AC-10). 승인 ①에서 사람이 승인했다.
  - 저장소 메서드는 `findBySocialAccountAndStatus`, `existsBySocialAccountAndStatus`다. #74 plan의 `findByIdAndStatus`와 같은 모양이다.
  - 삭제 상태인 회원은 API로 만들 수 없어 테스트에서 `Member.delete`로 만든다.
- 막혔거나 교정받은 것:
  - AI가 "탈퇴 티켓에서 한 번에 하는 쪽이 맞다"고 권했으나, 사람이 조회 조건은 탈퇴 기능과 따로 미리 해도 된다고 정했다. 다른 티켓의 범위 밖 항목도 지금 티켓에서 할 수 있는지 먼저 따진다.
  - 이 브랜치의 `check_review.py`에는 `--base`가 없다(PR #70 이전). main의 스크립트로 검사했다.
- 남은 일:
  - #71, #73, #74 브랜치에 이 변경을 merge로 반영한다(각 티켓의 대화에서). 이 대화에서는 다른 워크트리를 고치지 못한다.
  - #74 spec의 "가입과 로그인의 회원 조회에서 삭제 상태인 회원을 거르는 일" 줄과 #73 plan의 "삭제된 회원을 조회에서 가리지 않는다" 줄을 지운다.
  - 탈퇴 티켓이 정할 것: 로그인 계정의 유일 제약, 탈퇴할 때 로그인 계정 연결, 삭제 상태인 회원의 액세스 토큰과 리프레시 토큰.
  - 위키 PR #45(ACC-10)의 병합을 기다린다. 병합되면 spec 42의 `검토 중 정책`이 확정이 된다.
  - 이번 추가분은 리뷰어가 보지 않았다. 담당자가 요청하면 추가분 리뷰를 한다.

## #43 토큰 재발급과 로그아웃 (PR #71 수정: 재발급 경로 변경과 main 반영)
- 한 일:
  - 재발급 경로를 `POST /api/auth/refresh`에서 `POST /api/auth/reissue`로 바꿨다. 컨트롤러, 공개 경로, 테스트 3개 파일, spec, plan, `openapi.yml`이다. `openapi.yml`의 `operationId`와 스키마 이름도 코드에 맞춰 `reissueTokens`, `ReissueRequest`로 바꿨다. 커밋 하나다. `./gradlew build`는 통과했다.
  - PR 브랜치에 `origin/feat/42-google-login`을 merge하고, 이어서 `origin/main`을 merge했다. #42의 PR(#60)이 squash로 병합돼 main의 내용과 #42 브랜치의 내용이 같다. 그래서 둘째 merge에서 충돌한 부분은 이 브랜치의 것을 택했다(`-X ours`). #42 브랜치와 비교한 서버의 차이는 #43의 변경뿐임을 확인했다.
- 사람이 정한 것:
  - 재발급 경로는 `reissue`다. spec 45행에 이 결정을 적었다.
  - 경로 변경은 별도 커밋 하나로 둔다. 기존 커밋에 합치지 않는다.
  - `openapi.yml`의 `operationId`와 스키마 이름을 코드에 맞춘다.
  - 승인 ①을 다시 받는 대신 경로 변경을 승인한 것으로 한다.
- AI가 정한 것:
  - 처음에 main 반영을 rebase로 했다가 되돌렸다. 아래 "교정받은 것"을 본다. 되돌리기 전의 상태는 로컬 브랜치 `backup/43-rebased`에 남겼다.
- 막혔거나 교정받은 것:
  - 사람이 `openapi.yml`을 물었을 때 AI가 "저장소에 없다"고 답했다. 이 브랜치가 main보다 뒤처져 있어 #35의 `openapi.yml`이 없었을 뿐이다. 작업 시작 때 `git fetch`로 main과 비교하지 않았다.
  - AI가 PR #71이 이미 열려 있는데 확인하지 않고 "PR 전"이라고 판단해 rebase했다. PR을 만든 뒤에는 history를 다시 쓰지 않고 merge로 반영해야 한다. push 전에 `gh pr list`로 PR이 있는지 확인해 알렸고, 되돌렸다. 브랜치에서 history를 고치거나 main을 반영하기 전에 그 브랜치의 PR을 먼저 확인한다.
- 남은 일:
  - push는 담당자의 확인을 받고 한다. 일반 push로 올라간다(force push가 필요하지 않다).
  - PR #71의 기준 브랜치는 아직 `feat/42-google-login`이다. main으로 바꾼다.
  - 리뷰 뒤에 경로 변경 커밋과 merge가 더해졌다. 추가 리뷰가 필요한지 담당자가 정한다.
  - PR #71 본문과 설명 문서(`.explain/published.json`)의 경로가 `refresh`일 수 있다. 확인해 맞출지 정하지 않았다.
