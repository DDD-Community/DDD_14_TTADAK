# Plan: Google 계정으로 처음 들어온 사람의 가입

- 상태: 승인
- spec: `docs/spec/41-google-signup.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 의존성(`spring-boot-starter-security-oauth2-resource-server`)과 설정 값(Google 클라이언트 ID, JWT 비밀 키, 토큰 기간)을 더한다 | 없음 (뒤의 테스트가 쓴다) |
| 2 | 도메인: 회원의 `Nickname`, `SocialAccount`, `SocialProvider`, `Member.signUp`, `TermsType`, `Consent.agree`와 인증의 `RefreshToken.issue` | 도메인 단위 테스트: AC-7, R-MEMBER-1 (1자·2자·10자·11자, 자모, 공백, 특수문자). AC-8, R-MEMBER-4 (세 종류 중 하나가 빠짐). AC-12, R-MEMBER-5 (이용약관과 개인정보 수집·이용은 현재 약관 버전, 만 14세 이상은 버전 없음) |
| 3 | 저장소와 `MemberManager.signUp`: 필수 약관 확인, 이미 가입한 계정의 확인, 회원과 약관 동의의 저장, 유일 제약 위반을 409 `DEFAULT_CONFLICT`로 바꿈 | 구현 계층 테스트: AC-1 (저장된 회원, 로그인 계정, 약관 동의 3개와 약관 버전), AC-5, AC-6 (같은 닉네임의 두 회원이 가입됨, R-MEMBER-2), R-MEMBER-3의 DB 유일 제약, 거절할 때 아무것도 저장되지 않음 |
| 4 | `TokenManager.issue`: 액세스 토큰의 발급, 리프레시 토큰의 발급과 해시 저장 | 구현 계층 테스트: AC-2 (액세스 토큰의 회원 id와 만료 30분, 리프레시 토큰의 만료 14일), AC-3 (저장된 값이 원문이 아니라 해시) |
| 5 | 외부 연동: `GoogleIdTokenClient`가 Google의 공개 키로 ID 토큰을 확인한다 | 외부 연동 테스트 (JDK `HttpServer`로 공개 키를 주는 가짜 서버): 맞는 토큰은 `sub`와 이메일을 준다. AC-4 (서명, 발급자, 대상, 만료가 각각 틀린 토큰의 거절, 모르는 키의 토큰이 여러 번 와도 거절되고 공개 키를 매번 다시 받지 않음). 클라이언트 ID가 비어 있으면 설정 값을 만들 수 없음 |
| 6 | `SocialIdentityReader`와 `MemberService.signUp`: 로그인 종류에 맞는 확인, 가입, 토큰 발급의 흐름 | 응용 계층 통합 테스트 (Google은 fake): AC-9 (같은 Google 계정의 동시 가입. 성공 1건, 나머지 409: AC-5의 코드 또는 `DEFAULT_CONFLICT`). AC-4의 확인 단계 (ID 토큰 확인이 실패하면 아무것도 저장되지 않음) |
| 7 | Spring Security 설정: 무상태, 가입 API와 API 문서만 허용, 인증이 없으면 401 오류 응답. 표현 계층 테스트의 `SecurityTestConfig` 주석을 지금 설정에 맞춘다 | 표현 계층 테스트: AC-10 |
| 8 | `MemberController`, `MemberControllerDocs`, `MemberSignUpRequest`, `TokenResponse`, 오류 코드 2개 | 표현 계층 테스트: 가입 응답의 토큰, 요청 DTO의 검증이 도메인과 같음 (닉네임 규칙, 필수 약관 누락), 로그인 종류나 약관 종류가 아닌 값의 400, 서비스가 던진 오류 코드의 상태 (401, 409 2개) |
| 9 | E2E: 가입 여정 | E2E 테스트 (Google은 fake): AC-1 (가입 요청부터 DB까지), AC-12 (DB의 약관 버전), AC-3 (DB에 리프레시 토큰의 원문이 없음), AC-11 (로그에 세 토큰이 없음) |

## 구조
```
MemberController.signUp(MemberSignUpRequest)
  → MemberService.signUp(NewSocialAccount, NewMemberProfile, NewConsent)   트랜잭션 없음 (외부 호출)
      1. SocialIdentity identity = socialIdentityReader.find(socialAccount.provider(), socialAccount.idToken())
      2. Member member = memberManager.signUp(identity, profile.nickname(), consent.terms())   @Transactional
      3. return tokenManager.issue(member.getId())                                          @Transactional
  ← TokenResponse.from(IssuedTokens)
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 표현 (`member/presentation`) | `MemberController`, `MemberControllerDocs` | 가입 API |
| 표현 (`member/presentation/dto`) | `MemberSignUpRequest` | 요청과 검증. `toNewSocialAccount`, `toNewMemberProfile`, `toNewConsent`로 입력 DTO를 만든다 |
| 표현 (`auth/presentation/dto`) | `TokenResponse` | 액세스 토큰과 리프레시 토큰 |
| 응용 (`member/application`) | `MemberService` | 흐름. Google 확인이 외부 호출이라 서비스 메서드에는 트랜잭션이 없다 |
| 응용 (`member/application/dto`) | `NewSocialAccount(provider, idToken)`, `NewMemberProfile(nickname)`, `NewConsent(terms)` | 개념별 입력 (소셜 계정, 회원 정보, 가입 동의) |
| 구현 (`auth/implement`) | `SocialAuthClient` (인터페이스: `provider()`, `verify(token)`), `SocialIdentity` (record: `provider`, `subject`, `email`) | 소셜 로그인의 신원 확인의 약속. 로그인 종류마다 구현을 하나씩 둔다 |
| 구현 (`auth/implement`) | `SocialIdentityReader.find(provider, token)` | 로그인 종류에 맞는 `SocialAuthClient`를 골라 신원을 확인한다 |
| 구현 (`member/implement`) | `MemberManager.signUp` | `SocialIdentity`의 로그인 종류와 식별자로 자기 값 객체 `SocialAccount`를 만든다. 필수 약관 확인 → 이미 가입한 계정 확인 → 회원(닉네임, 이메일, 로그인 계정) 저장 → 약관 동의 저장(약관 종류마다 현재 약관 버전을 함께 기록). 하나의 트랜잭션. 저장은 즉시 반영(flush)해 유일 제약 위반을 이 메서드 안에서 409 `DEFAULT_CONFLICT`로 바꾼다 |
| 구현 (`auth/implement`) | `TokenManager.issue`, `IssuedTokens` (record) | 액세스 토큰 서명, 리프레시 토큰 생성과 해시 저장. 하나의 트랜잭션 |
| 외부 연동 (`auth/external`) | `GoogleIdTokenClient`, `GoogleProperties` | `SocialAuthClient`의 Google 구현. Nimbus `JwtDecoder`로 서명, 발급자, 대상, 만료를 확인한다. 공개 키는 Nimbus 키 소스로 캐시하고 다시 받는 횟수를 제한한다. 확인 실패와 다시 받기 제한에 걸린 토큰은 `AUTH_INVALID_SOCIAL_TOKEN`. 클라이언트 ID가 비어 있으면 서버가 뜨지 않는다 |
| 도메인 (`member/domain`) | `Member`, `Nickname`, `SocialAccount`, `SocialProvider`, `Consent`, `TermsType` | 불변식 R-MEMBER-1, R-MEMBER-4, R-MEMBER-5. `TermsType`이 종류마다 현재 약관 버전을 가진다(만 14세 이상은 없음) |
| 도메인 (`auth/domain`) | `RefreshToken` | |
| 인프라 (`member/infrastructure`) | `MemberRepository`, `ConsentRepository` | |
| 인프라 (`auth/infrastructure`) | `RefreshTokenRepository` | |
| 공통 (`shared/security`) | `SecurityConfig`, `JwtConfig` | 필터 체인과 401 응답, 액세스 토큰의 `JwtEncoder` |

- 통합 테스트와 E2E 테스트는 `SocialAuthClient`를 공통 테스트 설정의 fake 하나로 바꾼다. 테스트 클래스마다 설정을 다르게 하지 않는다.
- 회원과 인증은 서로를 참조한다(ADR-0010). 구조 검사는 회원과 인증을 한 묶음으로 보고 도메인 사이의 순환을 검사한다.
- 회원 저장과 토큰 저장은 서로 다른 트랜잭션이다. 토큰 저장이 실패하면 회원이 남는다(spec의 `안 할 것`).
