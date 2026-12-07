# Plan: 회차 도메인 설계와 API 계약 초안

- 상태: 승인
- spec: `docs/spec/81-section-domain.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `docs/domain/section.md` 작성: 개념, 용어, 애그리거트, 불변식, 관계 | AC-1, AC-2, AC-4 |
| 2 | `docs/architecture.md` 수정: 도메인 목록에 `section` 추가, `section` → `material` 참조 방향 추가 | AC-3 |
| 3 | `docs/domain/material.md` 수정: 처리 상태를 바꾸는 행위 4개, 불변식 R-MAT-6, 회차 도메인을 가리키는 관계 한 줄 | AC-5 |
| 4 | `docs/api/openapi.yml` 수정: 회차 목록과 나누는 상태 조회, 다시 나누기, 확정 | AC-6, AC-7, AC-8, AC-9 |
| 5 | 회차의 영어 이름을 `section`으로 바꾸기: `docs/api/openapi.yml` 전체, `.claude/rules/api-design.md`와 `.claude/rules/conventions.md`의 예시 | AC-10 |
| 6 | `docs/adr/0011-회차-경계를-ai로-나누기.md` 작성, `docs/architecture.md`의 외부 연동에 AI 추가 | AC-12 |
| 7 | 다시 나누기 실패의 동작 반영: `section.md`, `material.md`, `openapi.yml` | AC-11 |
| 8 | 파일별 나누기와 업로드의 `splitMethod` 삭제, 나누는 중 단계 설명 | AC-13 |
| 9 | 자료 업로드를 회차 나누기(`POST /sections/splits`)로 바꾸고 실패 이유 더하기 | AC-4, AC-5, AC-6, AC-14 |
