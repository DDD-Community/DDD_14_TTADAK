# Plan: 내 정보 조회

- 상태: 승인
- spec: `docs/spec/73-my-profile.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `MemberReader.find(memberId)`: 삭제 상태가 아닌 회원을 회원 id로 찾는다. 없으면 `DEFAULT_NOT_FOUND` | 구현 계층 테스트: AC-1의 회원 찾기 (회원이 둘일 때 넘긴 id의 회원을 돌려줌). AC-4 (삭제 상태인 회원의 id로 찾으면 거절됨). 없는 회원의 거절은 삭제 상태인 회원의 거절과 같은 한 줄이라 따로 테스트하지 않는다 |
| 2 | `MemberService.findProfile`, `MemberController.findProfile`, `MemberControllerDocs`, `MemberProfileResponse`: 내 정보 조회 API | 표현 계층 테스트: AC-1 (인증 정보의 회원 id를 서비스에 넘기고, 응답에 회원 id, 닉네임, 이메일, 로그인 종류, 초까지의 가입한 시각이 담김). AC-2 (인증 정보가 없는 요청은 401 `DEFAULT_UNAUTHENTICATED`). 만료와 서명은 42:AC-5가 보호된 경로 전체에 확인했다 |
| 3 | E2E: 가입, 로그인, 내 정보 조회. `LoginScenarioTest`의 여정에 단계를 더한다 | E2E 테스트 (Google은 fake): AC-1 (가입한 회원이 로그인해 받은 액세스 토큰으로 조회하면 가입한 닉네임, fake의 이메일, `GOOGLE`을 받음) |
| 4 | `docs/api/openapi.yml`의 `MemberProfile`에서 `role`과 `consents`를 빼고 `ConsentItem`을 지운다. `email`은 그대로 둔다 | AC-3 (`[문서]`). 구현의 응답 필드가 계약과 같은지 본다 |

## 구조
```
MemberController.findProfile(@AuthMember Long memberId)
  → MemberService.findProfile(memberId)     트랜잭션 없음 (조회 하나)
      1. return memberReader.find(memberId)
  ← MemberProfileResponse.from(Member)
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 표현 (`member/presentation`) | `MemberController`, `MemberControllerDocs` | 내 정보 조회 API. 경로 `/members/me`. 회원 id는 `@AuthMember`로 받는다 |
| 표현 (`member/presentation/dto`) | `MemberProfileResponse(memberId, nickname, email, provider, createdAt)` | `from(Member)`로 만든다. `provider`는 `SocialProvider`다 |
| 응용 (`member/application`) | `MemberService.findProfile` | 회원 엔티티를 돌려준다. 입력 DTO는 없다. 회원 id는 그대로 넘긴다 |
| 구현 (`member/implement`) | `MemberReader.find(Long memberId)` | 삭제 상태가 아닌 회원을 회원 id로 찾는다. 없으면 `DEFAULT_NOT_FOUND` |
| 인프라 (`member/infrastructure`) | `MemberRepository` | `findByIdAndStatus(Long id, EntityStatus status)`를 더한다. 구현 계층이 `EntityStatus.ACTIVE`를 넘긴다 |

- 서비스가 구현 계층 하나에 넘기기만 해서 응용 계층 통합 테스트는 두지 않는다(`.claude/rules/testing.md`의 "테스트의 역할").
- 표현 계층 테스트의 공통 설정은 모든 요청을 허용한다. 인증 정보는 `spring-security-test`의 `jwt()`로 넣고, 넣지 않은 요청은 `AuthMemberArgumentResolver`가 401로 거절한다.
- 응답의 시각은 `WebConfig`의 설정이 초까지만 내보낸다. 이 티켓은 설정을 바꾸지 않는다.
- #74(닉네임 바꾸기)가 같은 브랜치에서 갈라져 `MemberController`, `MemberControllerDocs`, `MemberService`, `MemberReader`, `docs/api/openapi.yml`을 함께 고친다. 나중에 병합되는 쪽이 충돌을 푼다. `MemberReader.find`가 양쪽에 생기면 하나로 합친다.
