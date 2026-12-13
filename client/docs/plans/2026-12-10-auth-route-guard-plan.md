# 로그인 라우트 가드와 로그인 후 원래 화면 복귀

- 상태: 진행 중
- 담당: HaYeong
- 관련: [이슈 #64](https://github.com/DDD-Community/DDD_14_TTADAK/issues/64), [app-foundation-plan](2026-12-07-app-foundation-plan.md) 3단계, [client-architecture](../specs/client-architecture.md), [client-api](../specs/client-api.md), [ADR 0009](../adr/0009-google-login.md)

## 목표

1. 로그인이 필요한 화면에 비로그인 상태로 들어오면 로그인 화면으로 보낸다.
2. 로그인 화면으로 보낼 때 원래 주소를 `?redirect=`로 넘기고, 로그인에 성공하면 그 주소로 돌아간다.
3. 세션이 끝났을 때(리프레시 토큰 무효, 다른 탭 로그아웃)도 같은 방식으로 지금 화면을 `redirect`에 담아 로그인 화면으로 보낸다.

## 설계

- **가드 위치**: pathless 레이아웃 라우트 `routes/_authenticated/route.tsx`의 `beforeLoad`. 로그인이 필요한 화면은 `routes/_authenticated/` 아래에 둔다. `/`(홈)를 이리로 옮긴다. `/login`, 404, 에러 화면은 밖에 둔다.
- **로그인 판단**: `features/auth`의 `ensureSignedIn(queryClient)`가 정한다.
  - 저장된 리프레시 토큰이 없으면 요청 없이 `false`.
  - 있으면 `GET /members/me`를 `ensureQueryData`로 확인한다(캐시가 있으면 요청하지 않음). 401이면 인터셉터가 재발급을 시도한다.
  - 실패했는데 그사이 토큰이 지워졌으면(재발급 무효, 다른 탭 로그아웃) `false`. 토큰이 남아 있으면(네트워크 오류 등) 에러를 그대로 던져 에러 화면에서 다시 시도하게 한다.
- **redirect**: 가드가 `false`면 `redirect({ to: '/login', search: { redirect: location.href } })`.
  - `/login`의 `validateSearch`는 `/`로 시작하는 앱 내부 경로만 받는다(`//`, `/\` 등 다른 출처로 나가는 값은 버린다). 열린 리다이렉트를 막는다.
  - `LoginPage`는 로그인에 성공하면 `redirect`가 있으면 그 주소로, 없으면 `/`로 간다(`navigate({ href })`).
- **세션 만료**: `App.tsx`의 `onSessionExpired`는 `/login`으로 바로 보내지 않고 `router.invalidate()`로 현재 라우트의 `beforeLoad`를 다시 돌린다. 토큰이 지워졌으므로 가드가 지금 주소를 `redirect`에 담아 보낸다. 공개 화면(로그인 등)에 있으면 아무 일도 없다.

## 범위 밖

- me 정보 전역 상태(foundation plan 4단계). 서버 데이터는 Query 캐시에 둔다.

## 단계

- [x] 1. redirect 값 검증 함수와 테스트
- [x] 2. `ensureSignedIn`과 테스트
- [x] 3. `_authenticated` 레이아웃 라우트 가드, `/`를 그 아래로 이동
- [x] 4. `/login` `validateSearch`, 로그인 성공 시 redirect로 이동
- [x] 5. `onSessionExpired`를 `router.invalidate()`로 변경
- [x] 6. 라우터 테스트(가드·redirect 왕복), `pnpm verify`
- [x] 7. spec(client-architecture 라우트 규칙, client-api 인증) 갱신, foundation plan 3단계 정리

## 검증 방법

- `pnpm verify`
- 브라우저: 토큰 없이 `/` 접속 → `/login?redirect=%2F`, 로그인 후 `/`로 복귀. localStorage 토큰을 지운 뒤 화면 이동 시 로그인 화면으로 이동.

## 진행 로그

- 2026-12-10: 가드는 pathless 레이아웃 `beforeLoad` + `/members/me`, 세션 만료는 `router.invalidate()`로 가드를 다시 돌리는 방식으로 결정.
- 2026-12-10: 1~6단계 구현. `validateSearch`가 키를 빼면 라우터가 원래 search를 남겨 `//evil.example`이 그대로 통과하던 것을 라우터 테스트로 발견, `redirect: undefined`로 덮게 고침. `pnpm verify` 통과(테스트 63개).
- 2026-12-10: 독립 리뷰 [필수] 0, [권장] 4. 테스트 보강 2건 반영(검증한 search의 redirect 제거 확인, 가드 서버 오류 시 에러 화면). 남긴 것: 다른 탭이 다른 계정으로 로그인했을 때 me 캐시가 남는 문제(ADR 0009 결과에 이미 적힌 한계), 탈퇴·삭제 회원이 /members/me에서 받는 code 처리(서버 code 확인 후 결정), onSessionExpired 연결 통합 테스트(App.tsx가 전역 router를 써서 테스트에서 주입할 수 없음).
- 2026-12-11: main 병합. 서버가 첫 로그인 때 바로 가입시키게 바뀌어(#143) `MEMBER_NOT_REGISTERED` 흔적(주석·테스트·ADR 0009·client-api)을 `AUTH_INVALID_SOCIAL_TOKEN` 기준으로 정리. 가입 화면이 없으므로 신규 회원의 redirect 전달도 필요 없다.
- 2026-12-11: 홈(`/`)에 임시 로그아웃 버튼 추가(UI는 정하지 않음). 서버 요청 결과와 상관없이 토큰을 지우고 `/login`으로 간다. 개발 서버 프록시가 `/api`를 떼고 넘기던 버그 수정(서버 경로도 `/api`로 시작). `pnpm dev:all` 추가.
- 2026-12-13: 리뷰 반영. 투명 Google 버튼을 세로 1.5배로 늘려 60px 로그인 버튼에 맞춤. 클릭이 버튼 아래쪽에서만 먹던 원인은 `opacity-0`이어서 `0.01`로 바꿈. `useLogout`의 `logout`이 mutate 옵션을 받고, 홈도 `logout`을 씀.
- 2026-12-14: main 병합(`routeTree.gen.ts`만 충돌, 다시 생성). 범위를 넓혀 로그아웃 뒤 이동은 `/`, 로그인한 사용자의 `/login` 접속도 `/`로 보내기로 함. 새 라우트(`/upload`, 회차 구분)의 가드는 후속 PR.
- 2026-12-14: 로그아웃 뒤 이동은 `/`가 아니라 `/login`으로 정정.
