# Spec: 내 정보 조회

- 상태: 승인
- 관련: `docs/domain/member.md`, ADR-0007, `docs/spec/41-google-signup.md`, `docs/spec/42-google-login.md`, `docs/spec/75-signup-require-email.md`, ACC-05 계정 설정, 에픽 #72

## 목표
로그인한 회원이 계정 탭의 프로필에 보일 자기 닉네임, 이메일, 로그인 종류를 본다.

## 범위
- 할 것:
  - 내 정보 조회 API. 액세스 토큰의 회원을 찾아 회원 id, 닉네임, 이메일, 로그인 종류, 가입한 시각을 돌려준다.
  - API 계약(`docs/api/openapi.yml`)의 `MemberProfile`을 회원 도메인에 맞춘다. `role`과 `consents`를 뺀다(2026-12-07 사용자 결정).
- 안 할 것:
  - 약관 동의의 조회. 프로필 화면이 쓰지 않는다(ACC-05 계정 설정).
  - 닉네임 변경(#74), 탈퇴, 내 학습 기록, 자료 관리
  - 액세스 토큰은 맞는데 그 회원이 없는 경우. 회원을 지우는 기능이 없어 지금은 만들 수 없다. 서버는 삭제 상태인 회원과 같이 404 `DEFAULT_NOT_FOUND`로 응답한다(AC-4).
  - 탈퇴한 회원의 액세스 토큰을 거절하는 일. 이 티켓은 삭제 상태인 회원을 조회하지 않을 뿐이다. 토큰을 거절하는 일은 탈퇴 티켓이 정한다.
  - 이메일이 없는 회원. 가입이 이메일 없는 ID 토큰을 거절하므로(`docs/spec/75-signup-require-email.md`) 만들 수 없다. 계약의 `email`은 필수 값이다(2026-12-07 사용자 결정).
  - 조회할 때 이메일을 Google의 값으로 고치는 일. 이메일은 가입 때 저장한 값 그대로다.

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 로그인한 회원이 내 정보를 조회한다 | 200. 그 회원의 회원 id, 닉네임, 이메일, 로그인 종류, 가입한 시각을 받는다. 다른 회원의 값은 받지 않는다 |
| AC-2 | 액세스 토큰 없이, 또는 만료됐거나 서명이 맞지 않는 액세스 토큰으로 내 정보를 조회한다 | 401 `DEFAULT_UNAUTHENTICATED` |
| AC-3 | [문서] `docs/api/openapi.yml`의 `MemberProfile` | 필드는 `memberId`, `nickname`, `email`, `provider`, `createdAt`이다. `role`과 `consents`가 없다. 쓰는 곳이 없어진 `ConsentItem`도 없다 |
| AC-4 | 삭제 상태인 회원이 내 정보를 조회한다 | 404 `DEFAULT_NOT_FOUND`. 그 회원의 값은 받지 않는다 |

## API
`docs/api/openapi.yml`의 `GET /members/me`(`getMyProfile`)와 `MemberProfile`이다. 이 티켓이 `MemberProfile`을 AC-3처럼 고친다.

- `provider`는 로그인 종류의 이름이고 지금은 `GOOGLE`만 있다.
- `createdAt`은 가입한 시각이다.
