# Plan: 가입한 회원의 Google 로그인과 액세스 토큰 확인

- 상태: 승인
- spec: `docs/spec/42-google-login.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 오류 코드 `MEMBER_NOT_REGISTERED`, `MemberRepository.findBySocialAccount`, `MemberReader.findForLogin`: 신원의 로그인 종류와 식별자로 회원을 찾는다 | 구현 계층 테스트: AC-3 (가입하지 않은 계정은 거절됨). AC-1의 회원 찾기 (가입한 계정은 그 회원을 돌려줌) |
| 2 | 리프레시 토큰을 회원당 하나로: `RefreshToken`의 회원 id에 유일 제약, `RefreshToken.reissue`(해시와 만료 시각을 바꿈), `RefreshTokenRepository`에 회원 id로 찾는 메서드, #41의 `TokenManager`에서 토큰을 만드는 일을 `TokenProvider`로 나누고 남은 `Manager`를 `AuthManager`로 바꾸고, `issueTokens`가 그 회원의 토큰이 있으면 새 토큰으로 바꾸고 없으면 저장(즉시 반영)하며 유일 제약 위반을 409 `DEFAULT_CONFLICT`로 바꿈 | 저장소 테스트: R-AUTH-1 (같은 회원의 리프레시 토큰을 둘 저장하면 DB가 거절함). 구현 계층 테스트: AC-1 (다시 발급하면 그 회원의 같은 행이 새 토큰으로 바뀌고 하나만 남음. 다른 회원의 토큰은 그대로) |
| 3 | `AuthService.login`과 입력 DTO `LoginSocialAccount`: ID 토큰 확인, 회원 찾기, 토큰 발급의 흐름 | 응용 계층 통합 테스트 (Google은 fake): AC-1 (가입한 회원의 로그인이 그 회원의 액세스 토큰과 리프레시 토큰을 주고, 회원이 늘지 않음). AC-2의 확인 단계 (ID 토큰 확인이 실패하면 리프레시 토큰이 저장되지 않음). AC-8 (리프레시 토큰이 있는 회원의 동시 로그인은 모두 성공하고, 없는 회원의 동시 로그인에서 거절은 409뿐이고, 어느 쪽이든 리프레시 토큰은 하나) |
| 4 | `JwtDecoder`(액세스 토큰용)와 Spring Security 설정: 리소스 서버로 액세스 토큰을 확인하고, 로그인 경로를 허용하고, 확인 실패를 401 오류 응답으로 바꾸고, 공개 경로에서는 `Authorization` 헤더를 읽지 않게 함(공개 경로 목록 하나를 허용 설정과 헤더 읽기에 함께 씀). `@AuthMember` 어노테이션과 `AuthMemberArgumentResolver`: 컨트롤러의 `Long` 파라미터에 인증한 회원의 id를 넣음 | 표현 계층 테스트 (`SecurityConfigTest`): 우리 키로 서명한 토큰은 통과하고 `@AuthMember` 파라미터에 토큰의 회원 id가 들어오고(AC-4의 통과), 다른 키로 서명한 토큰은 401(AC-5의 서명). AC-6 (로그인 경로는 인증 없이 통과하고, 만료된 토큰과 다른 키로 서명한 토큰을 붙여도 통과함). 토큰 없는 요청의 401은 41:AC-10이 이미 확인한다. 만료와 토큰이 아닌 값은 Spring의 확인이라 따로 테스트하지 않는다 |
| 5 | `AuthController`, `AuthControllerDocs`, `AuthLoginRequest`: 로그인 API | 표현 계층 테스트: 로그인 응답의 토큰 (AC-1), 서비스가 던진 오류 코드의 상태 (AC-2의 401, AC-3의 404) |
| 6 | E2E: 가입, 로그인, 테스트 전용 보호 API (`src/test`의 `GET /api/probe/member`가 `@AuthMember`로 받은 회원 id를 돌려줌) | E2E 테스트 (Google은 fake): AC-4 (가입한 회원의 id가 로그인으로 받은 액세스 토큰으로 부른 보호 API에 전달됨). AC-1 (로그인해도 회원이 하나이고 리프레시 토큰도 하나). AC-7 (로그에 세 토큰이 없음) |
| 7 | 로그인 계정으로 회원을 찾는 `MemberRepository`의 두 메서드를 상태를 함께 받는 메서드로 바꾼다(`findBySocialAccountAndStatus`, `existsBySocialAccountAndStatus`). `MemberReader.findForLogin`과 `MemberManager.signUp`이 `ACTIVE`를 넘긴다 | 구현 계층 테스트: AC-9 (삭제 상태인 회원의 로그인 계정으로 찾으면 `MEMBER_NOT_REGISTERED`로 거절됨). AC-10 (삭제 상태인 회원의 로그인 계정으로 가입하면 `DEFAULT_CONFLICT`로 거절되고 회원과 약관 동의가 늘지 않음) |

## 구조
```
AuthController.login(AuthLoginRequest)
  → AuthService.login(LoginSocialAccount)   트랜잭션 없음 (외부 호출)
      1. SocialIdentity identity = socialIdentityReader.find(account.provider(), account.idToken())
      2. Member member = memberReader.findForLogin(identity)
      3. return authManager.issueTokens(member.getId())             @Transactional
  ← TokenResponse.from(IssuedTokens)
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 표현 (`auth/presentation`) | `AuthController`, `AuthControllerDocs` | 로그인 API. 경로 `/auth/login` |
| 표현 (`auth/presentation/dto`) | `AuthLoginRequest` | 요청과 검증. `toLoginSocialAccount`로 입력 DTO를 만든다. `TokenResponse`는 가입과 같이 쓴다 |
| 응용 (`auth/application`) | `AuthService` | 흐름. Google 확인이 외부 호출이라 서비스 메서드에는 트랜잭션이 없다 |
| 응용 (`auth/application/dto`) | `LoginSocialAccount(provider, idToken)` | 로그인의 소셜 계정 개념 |
| 구현 (`member/implement`) | `MemberReader.findForLogin(SocialIdentity)` | 신원의 로그인 종류와 식별자로 자기 값 객체 `SocialAccount`를 만들어 삭제 상태가 아닌 회원을 찾는다(`findBySocialAccountAndStatus`에 `ACTIVE`를 넘긴다). 없거나 삭제 상태이면 `MEMBER_NOT_REGISTERED` |
| 구현 (`member/implement`) | `MemberManager.signUp` | 41에서 만든 그대로 쓰고, 이미 회원인지의 확인만 삭제 상태가 아닌 회원으로 좁힌다(`existsBySocialAccountAndStatus`에 `ACTIVE`를 넘긴다) |
| 구현 (`auth/implement`) | `SocialIdentityReader` | 41에서 만든 그대로 쓴다 |
| 구현 (`auth/implement`) | `TokenProvider` | #41의 `TokenManager`에서 나눈다. 토큰의 값을 만들 뿐 저장하지 않는다. 액세스 토큰(`createAccessToken`), 리프레시 토큰의 원문(`createRefreshToken`)과 해시(`hashRefreshToken`)와 만료 시각(`refreshTokenExpiresAt`) |
| 구현 (`auth/implement`) | `AuthManager.issueTokens` | 남은 `TokenManager`를 인증 애그리거트의 `Manager`로 이름을 바꾼다. 커지면 그때 나눈다. 회원의 리프레시 토큰이 있으면 새 토큰으로 바꾸고(R-AUTH-1), 없으면 처음 발급한다(`issueFirstRefreshToken`). 같은 행의 동시 변경은 DB가 차례로 처리한다. 하나의 트랜잭션. 처음 발급은 즉시 반영(flush)해 유일 제약 위반을 이 메서드 안에서 409 `DEFAULT_CONFLICT`로 바꾼다. 가입도 같은 메서드를 쓴다 |
| 인프라 (`member/infrastructure`) | `MemberRepository.findBySocialAccountAndStatus(SocialAccount, EntityStatus)`, `existsBySocialAccountAndStatus(SocialAccount, EntityStatus)` | 상태가 같은 회원만 로그인 계정으로 찾는다. 41의 `existsBySocialAccount`를 바꾼다 |
| 인프라 (`auth/infrastructure`) | `RefreshTokenRepository` | 회원 id로 리프레시 토큰을 찾는 메서드를 더한다 |
| 도메인 (`auth/domain`) | `RefreshToken` | 회원 id의 유일 제약. `reissue`가 해시와 만료 시각을 바꾼다 |
| 공통 (`shared/security`) | `JwtConfig`, `SecurityConfig` | `JwtConfig`가 액세스 토큰용 `JwtDecoder`(HS256, 발급 때와 같은 비밀 키)를 만든다. `SecurityConfig`가 리소스 서버(JWT)를 켜고, 확인 실패의 응답을 기존의 401 오류 응답으로 바꾼다. 공개 경로(`POST /api/members`, `POST /api/auth/login`, API 문서)의 목록을 한 곳에 두고, 허용 설정과 Bearer 헤더 읽기(공개 경로면 읽지 않음)에 같이 쓴다 |
| 공통 (`shared/web`) | `AuthMember`, `AuthMemberArgumentResolver` | `@AuthMember`는 컨트롤러의 `Long` 파라미터에 붙이는 어노테이션이고 API 문서에는 나오지 않는다. 리졸버가 인증 정보의 `Jwt`에서 `sub`를 읽어 회원 id로 넣는다. 인증 정보가 없으면 `DEFAULT_UNAUTHENTICATED`다. `WebConfig`가 리졸버를 등록한다 |
| 테스트 전용 (`src/test`) | 보호 API 컨트롤러 | `@AuthMember`로 받은 회원 id를 돌려준다 |

- 회원과 인증은 서로를 참조한다(ADR-0010). `AuthService`가 회원의 구현 계층(`MemberReader`)을 부르는 것은 그 예외 안이다.
- Google의 `JwtDecoder`는 `GoogleIdTokenClient` 안의 객체라 빈이 아니다. 액세스 토큰용 `JwtDecoder` 빈과 부딪히지 않는다.
- 로그인 로그는 `[AuthService] 로그인 - memberId={}`다. 토큰은 남기지 않는다.
- 통합 테스트와 E2E 테스트는 41과 같이 `SocialAuthClient`를 공통 테스트 설정의 fake로 바꾼다.
- 삭제 상태인 회원은 지금 API로 만들 수 없다. 이 티켓이 더하는 조회 조건을 확인하려고 `Member.delete`로 만든 회원으로 AC-9와 AC-10을 테스트한다.
