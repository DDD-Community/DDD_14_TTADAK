# Plan: 첫 Google 로그인의 계정 생성

- 상태: 승인
- spec: `docs/spec/138-login-creates-member.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | ID 토큰의 발급 시각 확인: `auth/external`에 발급 시각 검증기를 더하고 `GoogleIdTokenClient`의 검증에 넣는다 | 외부 연동 테스트(검증기, 고정한 시각): AC-7 (발급된 지 4분 59초인 토큰과 정확히 5분인 토큰은 통과한다), AC-6 (5분 1초인 토큰은 거절된다). 외부 연동 테스트(`GoogleIdTokenClientTest`): AC-6 (발급된 지 5분이 넘은 ID 토큰은 만료 전이어도 거절된다) |
| 2 | 첫 로그인의 가입: `MemberManager.findOrSignUp`을 만들고 `AuthService.login`이 부른다. `MemberManager.signUp`과 `MemberReader.findForLogin`은 지운다 | 구현 계층 테스트(`MemberManagerTest`): AC-1 (처음 온 신원이면 로그인 계정과 이메일로 회원이 저장되고 약관 동의는 저장되지 않는다), AC-2 (이미 회원인 신원이면 그 회원을 돌려주고 회원이 늘지 않는다), AC-5 (이메일이 없거나 비어 있는 처음 온 신원은 거절되고 회원이 저장되지 않는다). 응용 계층 통합 테스트(`AuthServiceTest`): AC-1 (처음 온 Google 계정으로 로그인하면 회원이 생기고 그 회원의 id로 액세스 토큰과 리프레시 토큰이 발급된다) |
| 3 | 겹친 로그인: `AuthManager.issueTokens`가 첫 리프레시 토큰의 저장에서 지면 먼저 저장된 리프레시 토큰을 새 토큰으로 바꾼다 | 응용 계층 통합 테스트(`AuthServiceConcurrencyTest`): AC-3 (처음 온 같은 Google 계정이 동시에 로그인하면 모두 성공하고 회원과 리프레시 토큰은 하나씩 남는다), AC-4 (리프레시 토큰이 없는 회원이 동시에 로그인하면 모두 성공하고 리프레시 토큰은 하나만 남는다) |
| 4 | 가입 API 삭제: 컨트롤러와 `MemberControllerDocs`의 `signUp`, `MemberService.signUp`, `MemberSignUpRequest`, `NewSocialAccount`, `NewConsent`, 오류 코드 둘, 공개 경로의 `POST /api/members`를 지운다. `AuthControllerDocs`의 로그인 설명을 고친다 | E2E 테스트(`LoginScenarioTest`): AC-1 (처음 온 사람이 로그인하면 회원과 로그인 계정이 저장되고, 받은 액세스 토큰으로 내 정보를 조회한다), AC-2 (다시 로그인해도 회원은 하나이고 리프레시 토큰도 하나다). 지우는 테스트는 아래 "지우는 테스트" |
| 5 | 문서: `docs/api/openapi.yml`을 spec의 `API` 표대로 고친다 | AC-8 (문서) |
| 6 | 문서: `.claude/rules/conventions.md`의 "입력 DTO"의 예를 "주문 요청은 주문 상품과 배송지로 나눈다"로, `.claude/rules/testing.md`의 E2E 기준 코드를 `LoginScenarioTest.java`로 바꾼다 | 없음 (문서) |

`docs/domain/member.md`, `docs/domain/auth.md`, ADR-0009, ADR-0010, `docs/architecture.md`의 "외부 연동"(AC-9)은 문서 작성 단계에서 고쳤다.

## 지우는 테스트
지우는 API(`POST /api/members`)와 지우는 거절(가입이 필요하다는 404, 이미 회원이라는 409)만 확인하는 테스트다.

| 파일 | 지우는 테스트 |
|---|---|
| `MemberControllerTest` | 가입의 테스트 다섯: 가입하면 액세스 토큰과 리프레시 토큰을 받는다, 닉네임 없는 가입 요청의 값을 소셜 계정과 가입 동의로 나눠 넘긴다, Google이 아닌 로그인 종류는 로그인 종류 필드로 거절된다, 약관 종류가 아닌 값은 약관 동의 필드로 거절된다, 가입이 거절되면 오류 코드의 상태와 메시지로 응답한다 |
| `MemberServiceTest` | 파일 전체. 가입의 테스트 둘이다 |
| `MemberServiceConcurrencyTest` | 파일 전체. 같은 Google 계정의 동시 가입은 AC-3의 테스트가 대신한다 |
| `MemberManagerTest` | 가입의 약관 동의 테스트 넷: 필수 약관 3개의 동의가 회원과 함께 저장된다, 약관 동의의 약관 버전이 함께 저장된다, 필수 약관이 빠지면 거절되고 회원도 저장되지 않는다, 이미 회원인 로그인 계정이라도 필수 약관이 빠지면 약관 동의로 거절된다 |
| `MemberManagerTest` | 이미 회원인 로그인 계정으로 가입하면 거절되고 아무것도 저장되지 않는다. AC-2의 테스트가 대신한다 |
| `MemberReaderTest` | 로그인 계정으로 찾는 테스트 셋: 가입한 로그인 계정으로 찾으면 그 회원을 돌려준다(AC-2의 테스트가 대신한다), 가입하지 않은 로그인 계정으로 찾으면 가입이 필요하다는 이유로 거절된다, 삭제 상태인 회원의 로그인 계정으로 찾으면 가입이 필요하다는 이유로 거절된다 |
| `SignUpScenarioTest` | 파일 전체. 저장의 확인은 `LoginScenarioTest`의 AC-1이 대신하고, 리프레시 토큰의 원문이 DB에 없는 것의 확인은 `LoginScenarioTest`로 옮긴다. 로그의 확인은 `LoginScenarioTest`에 이미 있다 |
| `SecurityConfigTest` | 가입 API는 인증 없이 부를 수 있다, 가입 API 경로라도 가입이 아닌 요청은 인증 없이 부를 수 없다 |
| `AuthControllerTest` | "로그인이 거절되면 오류 코드의 상태와 메시지로 응답한다"의 사례에서 `MEMBER_NOT_REGISTERED`와 `DEFAULT_CONFLICT`를 뺀다 |

## 고치는 테스트
- `MemberManagerTest`의 "삭제 상태인 회원의 로그인 계정으로 가입하면 충돌로 거절되고 아무것도 저장되지 않는다"와 "이메일이 없거나 비어 있는 신원으로 가입하면 거절되고 아무것도 저장되지 않는다"는 `findOrSignUp`을 부르게 고친다. 확인하는 내용은 그대로다.
- `AuthServiceConcurrencyTest`의 "리프레시 토큰이 없는 회원이 동시에 로그인하면 저장에서 진 요청은 충돌로 거절되고 리프레시 토큰은 하나만 남는다"는 AC-4의 테스트로 바꾼다. 모든 요청이 성공하는지 확인한다.
- `LoginScenarioTest`와 `TokenRefreshScenarioTest`는 준비 단계의 가입 요청을 로그인 요청으로 바꾼다.
- `ConsentTest`의 `@Covers`에서 `R-MEMBER-4`를 지운다. `docs/domain/member.md`의 규칙에서 빠졌다.

## 구조
새 클래스는 발급 시각 검증기 하나다. 로그인의 서비스는 회원을 찾는 호출을 찾거나 가입시키는 호출로 바꾼다.

```
AuthService.login(LoginSocialAccount)                    트랜잭션 없음 (외부 호출)
  1. identity = socialIdentityReader.find(provider, idToken)
       GoogleIdTokenClient가 서명, 발급자, 대상, 만료, 발급 시각을 확인한다
  2. member = memberManager.findOrSignUp(identity)        트랜잭션 없음
       로그인 계정으로 회원을 찾는다 → 있으면 그 회원
       없으면 이메일 확인 → Member.signUp 저장
       저장이 유일 제약에 걸리면 로그인 계정으로 회원을 다시 찾는다 → 없으면 DEFAULT_CONFLICT
  3. tokens = authManager.issueTokens(member.getId())     트랜잭션 없음
       회원의 리프레시 토큰을 찾는다 → 있으면 reissue 저장
       없으면 RefreshToken.issue 저장
       저장이 유일 제약에 걸리면 회원의 리프레시 토큰을 다시 찾아 reissue 저장 → 없으면 DEFAULT_CONFLICT
```

`findOrSignUp`과 `issueTokens`는 저장이 하나씩이라 `@Transactional`을 선언하지 않는다. PostgreSQL은 제약을 위반한 트랜잭션에서 다음 쿼리를 받지 않는다. 그래서 먼저 저장된 것을 다시 찾는 조회는 저장과 다른 트랜잭션이어야 한다. 저장소의 호출 하나가 트랜잭션 하나다. `issueTokens`는 트랜잭션 밖에서 `reissue`한 리프레시 토큰을 `save`로 저장한다.

| 계층 | 클래스 | 바뀌는 것 |
|---|---|---|
| 표현 (`auth/presentation`) | `AuthControllerDocs` | 로그인의 설명을 고친다. 요청과 응답의 DTO는 그대로다 |
| 표현 (`member/presentation`) | `MemberController`, `MemberControllerDocs` | `signUp`을 지운다. `MemberSignUpRequest`는 지운다 |
| 응용 (`auth/application`) | `AuthService` | `login`이 `MemberReader` 대신 `MemberManager`에 의존한다. 의존은 `SocialIdentityReader`, `MemberManager`, `AuthManager`다. 입력 DTO(`LoginSocialAccount`)는 그대로다 |
| 응용 (`member/application`) | `MemberService` | `signUp`을 지운다. 의존은 `MemberReader` 하나다. `NewSocialAccount`와 `NewConsent`는 지운다 |
| 구현 (`member/implement`) | `MemberManager` | `signUp`을 `findOrSignUp`으로 바꾼다. 약관 종류를 받지 않고 약관 동의를 저장하지 않는다. 의존은 `MemberRepository` 하나다 |
| 구현 (`member/implement`) | `MemberReader` | `findForLogin`을 지운다 |
| 구현 (`auth/implement`) | `AuthManager` | `issueTokens`의 `@Transactional`을 빼고, 첫 저장이 유일 제약에 걸리면 먼저 저장된 리프레시 토큰을 바꾼다. `reissueTokens`와 `expireRefreshToken`은 그대로다 |
| 외부 연동 (`auth/external`) | 발급 시각 검증기 (새 클래스), `GoogleIdTokenClient` | 검증기는 `Clock`과 받는 시간(5분)으로 ID 토큰의 발급 시각을 확인한다. `GoogleIdTokenClient`는 검증기를 서버의 시계로 만들어 검증에 더한다. 5분은 코드의 상수다 |
| 공통 (`shared`) | `ErrorCode`, `SecurityConfig` | 오류 코드 둘과 공개 경로의 `POST /api/members`를 지운다 |

`Consent`, `TermsType`, `ConsentRepository`는 그대로 둔다. 제품 코드에서 부르는 곳이 없어진다.
