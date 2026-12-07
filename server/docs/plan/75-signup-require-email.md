# Plan: 가입에서 이메일 없는 ID 토큰 거절하기

- 상태: 승인
- spec: `docs/spec/75-signup-require-email.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 도메인: `Member.signUp`이 이메일이 없거나 비어 있으면 회원을 만들지 않는다. `member.email`을 not null로 매핑한다 | 도메인 단위 테스트: AC-2, R-MEMBER-6 (이메일 null, 빈 문자열, 공백만 있는 값은 거절. 이메일이 있으면 만들어짐). 저장소 테스트: AC-2, R-MEMBER-6 (이메일이 null인 행의 삽입을 DB가 거절) |
| 2 | 구현: `MemberManager.signUp`이 저장하기 전에 `SocialIdentity`의 이메일이 없거나 비어 있으면 `AUTH_INVALID_SOCIAL_TOKEN`으로 거절한다 | 구현 계층 테스트: AC-1 (이메일이 null인 신원과 빈 문자열인 신원이 거절되고, 회원과 약관 동의가 저장되지 않는다) |
| 3 | 문서: `docs/api/openapi.yml`의 가입 설명에 이 거절을 더한다 | 없음 (문서) |

## 구조
서비스의 호출 순서와 의존은 바뀌지 않는다.

```
MemberService.signUp(NewSocialAccount, NewMemberProfile, NewConsent)   트랜잭션 없음 (외부 호출)
  1. identity = socialIdentityReader.find(...)
  2. member = memberManager.signUp(identity, nickname, terms)           @Transactional
       필수 약관 확인 → 이메일 확인(새) → 이미 가입한 계정 확인 → 저장
  3. tokenManager.issue(member.getId())
```

| 계층 | 클래스 | 바뀌는 것 |
|---|---|---|
| 구현 (`member/implement`) | `MemberManager` | `signUp`이 이메일을 확인한다. 이메일이 없으면 `CustomException(AUTH_INVALID_SOCIAL_TOKEN)`을 던진다. 오류 코드는 새로 만들지 않는다 |
| 도메인 (`member/domain`) | `Member` | `signUp`이 이메일의 값이 없는 것을 거절한다 (R-MEMBER-6). 사용자 입력의 거절은 구현 계층이 앞서 맡아, 도메인의 거절은 표준 예외다. `email` 필드는 `@Column(nullable = false)` |
