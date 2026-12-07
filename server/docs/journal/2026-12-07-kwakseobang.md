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
