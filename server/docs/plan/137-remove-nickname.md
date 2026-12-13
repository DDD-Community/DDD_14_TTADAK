# Plan: 회원 닉네임 삭제

- 상태: 승인
- spec: `docs/spec/137-remove-nickname.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 닉네임 변경 삭제: 컨트롤러, `MemberControllerDocs`, 서비스, `MemberManager`의 `changeNickname`과 `Member.changeNickname`, `MemberNicknameChangeRequest`, `MemberNicknameResponse`, `UpdateNickname`을 지운다 | 새 테스트 없음. 지우는 테스트는 아래 "지우는 테스트"의 닉네임 변경 줄 |
| 2 | 회원의 닉네임 삭제: 가입 요청의 `nickname`, `NewMemberProfile`, `Member`의 닉네임, `Nickname`, 프로필 응답의 `nickname`을 지운다. 가입의 서비스와 `MemberManager`는 닉네임을 받지 않는다 | 표현 계층 테스트: AC-1 (`nickname` 없는 가입 요청의 값을 소셜 계정과 가입 동의로 나눠 넘긴다), AC-2 (내 정보의 응답에 회원 id, 이메일, 로그인 종류, 가입한 시각이 있고 `nickname` 경로가 없다). 구현 계층 테스트: AC-1 (처음 온 사람이 가입하면 이메일과 로그인 계정이 저장된다). E2E 테스트: AC-1 (`nickname` 없는 요청으로 가입하면 회원, 로그인 계정, 약관 동의가 저장되고 토큰을 받는다), AC-2 (가입한 회원이 로그인해 내 정보를 조회하면 회원 id, 이메일, 로그인 종류, 가입한 시각을 받는다) |
| 3 | 문서: `docs/api/openapi.yml`에서 spec의 `API` 표대로 닉네임을 지운다 | AC-3 (문서) |
| 4 | 문서: `.claude/rules/conventions.md`의 예 둘을 바꾼다. "설계"의 `changeNickname` 예는 "조회에서 이미 거르는 삭제된 회원을 도메인 행위에서 다시 거절하지 않는다"로, "검증"의 용어 표의 예는 "R-SECTION-5 회차의 제목 규칙"으로 바꾼다 | 없음 (문서) |

`docs/domain/member.md`(AC-4)는 문서 작성 단계에서 고쳤다.

## 지우는 테스트
지우는 규칙(R-MEMBER-1, R-MEMBER-2)과 지우는 API(74 spec)만 확인하는 테스트다.

| 파일 | 지우는 테스트 |
|---|---|
| `NicknameTest` | 파일 전체 (R-MEMBER-1) |
| `MemberTest` | 닉네임을 바꾸면 회원의 닉네임이 받은 닉네임이 된다 |
| `MemberManagerTest` | 다른 회원이 쓰는 닉네임으로 가입하면 가입되고 두 회원의 닉네임이 같다 (R-MEMBER-2) |
| `MemberManagerTest` | 닉네임이 규칙에 맞지 않으면 거절되고 회원도 약관 동의도 저장되지 않는다 |
| `MemberManagerTest` | 닉네임 변경의 테스트 넷: 닉네임을 바꾸면 저장된 회원의 닉네임이 바뀐다, 다른 회원이 쓰는 닉네임으로 바꾸면 바뀌고 두 회원의 닉네임이 같다, 규칙을 어긴 닉네임으로 바꾸면 거절되고 저장된 닉네임은 그대로다, 삭제 상태인 회원의 닉네임을 바꾸면 거절되고 저장된 닉네임은 그대로다 |
| `MemberControllerTest` | 닉네임을 바꾸면 인증한 회원의 닉네임이 바뀌고 바뀐 닉네임을 받는다 |
| `SignUpScenarioTest` | 가입한 회원이 받은 액세스 토큰으로 닉네임을 바꾸면 응답과 저장된 닉네임이 바뀐다 |

## 고치는 테스트
확인하는 내용은 그대로 두고 닉네임만 뺀다.

- `MemberFixture`에서 닉네임을 지운다. Fixture의 `nickname(...)`을 부르는 테스트(`AuthServiceTest`, `AuthServiceConcurrencyTest`, `MemberServiceTest`, `MemberReaderTest`, `MemberRepositoryTest`, `MemberControllerTest`)는 그 호출을 지운다.
- `MemberReaderTest`의 "회원 id로 찾으면 그 회원을 돌려준다"는 찾은 회원을 닉네임 대신 로그인 계정으로 확인한다.
- 가입 요청의 본문을 만드는 테스트(`MemberControllerTest`, `SignUpScenarioTest`, `LoginScenarioTest`, `TokenRefreshScenarioTest`)는 본문에서 `nickname`을 지운다.

## 구조
새 클래스는 없다. 가입의 호출 순서와 의존은 그대로이고 닉네임 인자만 빠진다.

```
MemberService.signUp(NewSocialAccount, NewConsent)        트랜잭션 없음 (외부 호출)
  1. identity = socialIdentityReader.find(...)
  2. member = memberManager.signUp(identity, terms)        @Transactional
       필수 약관 확인 → 이메일 확인 → 이미 가입한 계정 확인 → 저장
  3. authManager.issueTokens(member.getId())

MemberService.findProfile(memberId)                       그대로
MemberService.changeNickname                              지움
```

| 계층 | 클래스 | 바뀌는 것 |
|---|---|---|
| 표현 (`member/presentation`) | `MemberController`, `MemberControllerDocs` | `changeNickname`을 지운다. 가입은 소셜 계정과 가입 동의만 넘긴다. 가입과 내 정보 조회의 설명에서 닉네임을 지운다 |
| 표현 (`member/presentation/dto`) | `MemberSignUpRequest`, `MemberProfileResponse` | `nickname` 필드를 지운다. `MemberNicknameChangeRequest`와 `MemberNicknameResponse`는 지운다 |
| 응용 (`member/application`) | `MemberService` | `signUp`이 `NewMemberProfile`을 받지 않는다. `changeNickname`을 지운다. `NewMemberProfile`과 `UpdateNickname`은 지운다 |
| 구현 (`member/implement`) | `MemberManager` | `signUp`이 닉네임을 받지 않는다. `changeNickname`을 지운다 |
| 도메인 (`member/domain`) | `Member` | 닉네임 필드와 `changeNickname`을 지운다. `signUp`은 로그인 계정과 이메일을 받는다. `Nickname`은 지운다 |
