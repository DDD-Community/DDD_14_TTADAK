# Plan: 회차 도메인 설계와 API 계약 초안

- 상태: 승인
- spec: `docs/spec/81-section-domain.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `docs/domain/section.md` 작성: 개념, 용어, 애그리거트, 불변식, 관계 | AC-1, AC-2, AC-4 |
| 2 | `docs/architecture.md` 수정: 도메인 목록에 `section` 추가, `section` → `material` 참조 방향 추가 | AC-3 |
| 3 | `docs/domain/material.md` 수정: 처리 상태를 바꾸는 행위 4개, 불변식 R-MAT-6, 회차 도메인을 가리키는 관계 한 줄 | AC-5 |
| 4 | `docs/api/openapi.yml` 수정: 회차 목록 조회, 다시 나누기, 확정 | AC-6, AC-7, AC-8, AC-9 |
| 5 | 회차의 영어 이름을 `section`으로 바꾸기: `docs/api/openapi.yml` 전체, `.claude/rules/api-design.md`와 `.claude/rules/conventions.md`의 예시 | AC-10 |
| 6 | `docs/adr/0011-회차-경계를-ai로-나누기.md` 작성, `docs/architecture.md`의 외부 연동에 AI 추가 | AC-12 |
| 7 | 다시 나누기 실패의 동작 반영: `section.md`, `material.md`, `openapi.yml` | AC-11 |
| 8 | 파일별 나누기와 업로드의 `splitMethod` 삭제, 나누는 중 단계 설명 | AC-13 |
| 9 | 자료 업로드(`POST /materials`)의 응답을 202로 바꾸고 실패 이유 더하기 | AC-4, AC-5, AC-14 |
| 10 | 처리 상태 조회(`GET /materials/{materialId}/status`)를 더하고 자료 상세 조회를 지우기 | AC-9, AC-15 |
| 11 | 초안과 회차를 나누기: `section.md`의 용어, 애그리거트, 불변식 R-SECTION-8, 관계. `material.md`의 용어 맞추기 | AC-1, AC-2, AC-4, AC-11 |
| 12 | 초안 조회(`GET /materials/{materialId}/draft`)를 더하고, 확정 요청이 최종 회차 목록을 받게 하고, 회차 목록 조회를 확정한 회차로 바꾸기 | AC-6, AC-8, AC-9, AC-16 |
| 13 | 계약의 여섯 경로의 설명에 화면이 부르는 때와 다음에 부를 경로 적기 | AC-17 |
| 14 | 내 자료 목록 조회(`GET /materials`)의 응답과 정렬을 내 자료 화면에 맞추기 | AC-18 |
| 15 | 필사 API 초안(`/attempts`)과 그 스키마 지우기 | AC-19 |
| 16 | 초안을 자료의 속성으로 옮기기: `section.md`, `material.md`, `architecture.md`. 마지막 나누기 성공 여부를 계산하는 값으로 바꾸고, 회차를 바꾸지 않는 불변식과 문장을 만드는 트랜잭션 더하기 | AC-1, AC-2, AC-4, AC-5 |
