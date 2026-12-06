# Plan: 토큰 재발급과 로그아웃

- 상태: 승인
- spec: `docs/spec/43-token-refresh-logout.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 오류 코드 `AUTH_INVALID_REFRESH_TOKEN`, `RefreshToken.validateUsable`(만료 시각이 지금이거나 지났으면 이 오류로 거절), `RefreshToken.expire`(만료 시각을 지금으로) | 도메인 테스트: R-AUTH-2 (만료 시각 전은 통과하고, 만료 시각과 같은 순간과 지난 뒤는 거절함). R-AUTH-3 (`expire` 뒤에는 `validateUsable`이 거절함) |
| 2 | `RefreshTokenRepository.findByTokenHash`, `AuthManager.reissueTokens`(해시로 찾고, 없으면 거절하고, 사용을 확인하고, 새 토큰으로 바꾸고 새 액세스 토큰과 함께 줌), `AuthManager.expireRefreshToken`(회원의 리프레시 토큰을 만료시킴) | 구현 계층 테스트: AC-1 (그 회원의 같은 행이 새 토큰으로 바뀌고 하나만 남고 만료는 새로 14일 뒤이고 다른 회원은 그대로이며, 새 액세스 토큰은 그 회원의 것임). AC-3 (바뀐 이전 토큰은 거절됨). AC-4 (저장돼 있지 않은 값은 거절됨). AC-5 (만료된 토큰은 거절되고 저장된 값이 그대로임). AC-8 (그 회원의 리프레시 토큰만 만료됨) |
| 3 | `AuthService.reissueTokens`, `AuthService.logout`과 입력 DTO `ReissueTokens`: 재발급과 로그아웃의 흐름 | 없음. 서비스의 두 메서드는 구현 계층 호출 하나씩이라 응용 계층 통합 테스트를 두지 않는다(`.claude/rules/testing.md`의 "테스트의 역할"). 거절은 구현 계층 테스트(작업 2)가, 여러 요청을 이은 흐름은 E2E 테스트(작업 6)가 확인한다 |
| 4 | `SecurityConfig`의 공개 경로에 `POST /api/auth/refresh`를 더함 | 표현 계층 테스트 (`SecurityConfigTest`): AC-7 (인증 없이 통과하고, 만료됐거나 다른 키로 서명한 액세스 토큰을 붙여도 통과함). AC-11 (로그아웃은 토큰 없이, 만료된 토큰과 다른 키로 서명한 토큰과 토큰이 아닌 값을 붙여 부르면 401임) |
| 5 | `AuthController`, `AuthControllerDocs`, `AuthReissueRequest`: 재발급 API와 로그아웃 API | 표현 계층 테스트: 재발급 응답의 토큰 (AC-1). 서비스가 던진 오류 코드의 상태 (AC-3의 401). 리프레시 토큰이 없거나 빈 값이면 400 (AC-6). 로그아웃 응답이 200이고 `data`가 `null`이며 서비스에 인증한 회원의 id가 넘어감 (AC-8) |
| 6 | E2E | E2E 테스트 (Google은 fake): 가입, 재발급, 이전 토큰의 거절 (AC-1, AC-2, AC-3). 로그아웃, 로그아웃 전에 받은 토큰의 거절 (AC-8, AC-9). 다시 로그인한 뒤 재발급 (AC-10). 액세스 토큰이 맞지 않는 로그아웃의 거절과, 그 뒤에도 되는 재발급 (AC-11). 재발급과 로그아웃의 로그에 액세스 토큰과 리프레시 토큰이 없음 (AC-12) |

## 구조
```
AuthController.reissueTokens(AuthReissueRequest)            공개 경로
  → AuthService.reissueTokens(ReissueTokens)                트랜잭션 없음 (구현 계층 호출 하나)
      1. return authManager.reissueTokens(reissueTokens.refreshToken())     @Transactional
  ← TokenResponse.from(IssuedTokens)

AuthController.logout(@AuthMember Long memberId)
  → AuthService.logout(Long memberId)                       트랜잭션 없음 (구현 계층 호출 하나)
      1. authManager.expireRefreshToken(memberId)           @Transactional
  ← ApiResponse.success()
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 표현 (`auth/presentation`) | `AuthController`, `AuthControllerDocs` | 재발급 `POST /auth/refresh`, 로그아웃 `POST /auth/logout`. 컨트롤러, Docs, 서비스의 메서드 이름은 `reissueTokens`, `logout`으로 같다 |
| 표현 (`auth/presentation/dto`) | `AuthReissueRequest` | `refreshToken` 필수(`@NotBlank`). `toReissueTokens`로 입력 DTO를 만든다. 응답은 `TokenResponse`를 쓴다 |
| 응용 (`auth/application`) | `AuthService` | 두 흐름. 구현 계층의 호출이 하나씩이라 서비스 메서드에는 트랜잭션이 없고 `AuthManager`의 메서드가 연다 |
| 응용 (`auth/application/dto`) | `ReissueTokens(refreshToken)` | 재발급의 리프레시 토큰 개념. 로그아웃은 회원 id 하나라 입력 DTO 없이 그대로 넘긴다 |
| 구현 (`auth/implement`) | `AuthManager.reissueTokens` | 리프레시 토큰의 원문을 해시로 바꿔 찾는다(`TokenProvider.hashRefreshToken`). 없으면 `AUTH_INVALID_REFRESH_TOKEN`. 현재 시각으로 `validateUsable`을 부르고, 새 토큰의 값으로 `reissue`한 뒤 그 회원의 새 액세스 토큰과 함께 `IssuedTokens`로 준다. 하나의 트랜잭션 |
| 구현 (`auth/implement`) | `AuthManager.expireRefreshToken` | 회원 id로 리프레시 토큰을 찾아 현재 시각으로 `expire`한다. 없으면 아무것도 하지 않는다. 하나의 트랜잭션 |
| 인프라 (`auth/infrastructure`) | `RefreshTokenRepository.findByTokenHash` | 해시로 찾는다 |
| 도메인 (`auth/domain`) | `RefreshToken` | `validateUsable(now)`, `expire(now)`를 더한다. 도메인 객체는 현재 시각을 인자로 받는다 |
| 공통 (`shared/security`) | `SecurityConfig` | 공개 경로에 `POST /api/auth/refresh`를 더한다 |
| 공통 (`shared/error`) | `ErrorCode` | `AUTH_INVALID_REFRESH_TOKEN` (401, WARN) |

- `AuthManager`는 이미 `issueTokens`를 가진다. 재발급의 토큰 값 만들기(`TokenProvider`)는 그대로 쓴다. `AuthManager`가 커지면 그때 나눈다.
- 로그는 `[AuthManager] 토큰 재발급 - memberId={}`, `[AuthService] 로그아웃 - memberId={}`다. 재발급의 회원 id는 `AuthManager`만 알아서 거기서 남긴다. 토큰은 남기지 않는다.
- 통합 테스트와 E2E 테스트는 41, 42와 같이 `SocialAuthClient`를 공통 테스트 설정의 fake로 바꾼다.
