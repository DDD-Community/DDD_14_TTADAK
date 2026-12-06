# Plan: 커밋 크기 표시, 테스트·구현 커밋 나누기, 설명 문서 게시

- 상태: 승인
- spec: `docs/spec/47-commit-size-report.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `check_review.py`: `commits[].files`를 `server/` 기준의 경로 목록으로 받는다(`server/` 밖은 `../`로 시작). `git diff --numstat -z origin/main...HEAD`로 파일별 줄 수를 읽고, 커밋마다 합치고, 빠지거나 겹친 파일을 알린다. 센 값은 `.review/`에 파일로 써서 화면에 넘긴다 | 임시 git 저장소에서 실행해 확인: AC-3, AC-4(폴더 경로), AC-5(빠진 파일), AC-6(겹친 파일), AC-7(빈 목록), AC-8(이름 바꾼 파일, 바이너리 파일, 한글 파일 이름) |
| 2 | `code-review.html`: 총 변경 파일 수와 커밋별 파일 수, 추가·삭제한 줄 수, 경로를 보인다 | 만든 화면을 브라우저로 열어 확인: AC-1(`server/` 밖의 파일 포함), AC-2, AC-7("승인 뒤 작성"), AC-21(추가는 초록, 삭제는 빨강) |
| 3 | `code-review-data.md`, `review-view.md`, `check_review.py`의 설명: `commits`의 새 형식과 검사를 적는다 | 문서를 읽어 확인: AC-3, AC-4, AC-7 |
| 4 | `pr.md`: "묶는 기준"의 순서, 테스트, 빌드를 고치고 커밋 수의 기준을 적는다 | 문서를 읽어 확인: AC-9, AC-10, AC-11, AC-12 |
| 5 | `explain-diff/SKILL.md`: 게시, 링크와 공개 방법 알림, 게시할 수 없을 때, 같은 아티팩트의 갱신을 적는다. 게시한 링크와 브랜치는 `.explain/`에 파일로 남긴다. PR이 이미 있을 때의 링크 추가를 적는다 | 문서를 읽어 확인: AC-13, AC-14, AC-15, AC-16, AC-18 |
| 6 | `pr.md`의 "PR": `.explain/`에 게시한 링크가 있으면 체크리스트의 문장 옆에 넣고, 공개가 아니면 알린다 | 문서를 읽어 확인: AC-17 |
| 7 | `explain-diff/assets/template.html`: Pretendard 주소를 `cdn.jsdelivr.net/npm/pretendard@1.3.9/…`로 바꾼다. 글꼴 요청을 설명하는 `SKILL.md`의 문장을 맞춘다 | AC-19: 주소가 응답하는지 확인하고, 템플릿 견본을 비공개 아티팩트로 게시해 글꼴을 확인 |
| 8 | `explain-diff/SKILL.md`의 "In this harness"와 `description`: 선택이라는 문장과 "AI가 스스로 실행하지 않는다"를 지우고, 지적 처리가 끝난 뒤 승인 ②의 보고 전에 실행한다고 적는다 | 문서를 읽어 확인: AC-13 |
| 9 | `work/SKILL.md`, `review-and-report.md`, `docs/guide/flow.md`: 지적 처리 뒤 승인 ②의 보고 전에 `explain-diff`를 실행하는 단계를 적고, 흐름 표의 "선택. PR의 조건이 아니다"를 고친다 | 문서를 읽어 확인: AC-13 |
| 10 | `report/SKILL.md`, `review-view.md`, `code-review.html`: 터미널 보고에 설명 문서 링크를 보이게 하고, 선택지 표에서 `/explain-diff`를 빼고 문서를 읽고 퀴즈를 푼 뒤 승인한다는 문장을 넣는다 | 만든 화면을 브라우저로 열어 확인, 문서를 읽어 확인: AC-20 |
