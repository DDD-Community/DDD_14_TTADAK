# Plan: 검증 규칙의 중복 제거와 수용 기준 점검 추가

- 상태: 승인
- spec: `docs/spec/116-validation-dedup.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `.claude/rules/conventions.md`의 "검증"과 "API 문서" | AC-1, AC-2 |
| 2 | `.claude/rules/testing.md`의 "테스트의 역할" | AC-3 |
| 3 | `.claude/skills/work/references/documents.md`의 스스로 확인하는 목록 | AC-4 |
| 4 | `MemberControllerTest`에서 닉네임 규칙의 거절 테스트 두 개를 지운다 | 전체 검사 통과 |
| 5 | `MemberSignUpRequest`와 `MemberNicknameChangeRequest`에서 `@Pattern`을 뺀다 | AC-5, 전체 검사 통과 |
| 6 | `MemberControllerTest`에서 필수 약관 거절 테스트를 지우고, `MemberSignUpRequest`에서 `@RequiredTermsAgreed`를 빼고 `RequiredTermsAgreed`와 그 검증기를 지운다 | AC-6, 전체 검사 통과 |
| 7 | `docs/architecture.md`의 "계층의 책임"에서 요청 DTO 검증의 예외 문장을 지운다 | 낡은 문장 없음 |
