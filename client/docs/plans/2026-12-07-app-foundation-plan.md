# 라우팅·앱 셸·API 클라이언트 기반 구성

- 상태: 진행 중
- 담당: HaYeong
- 관련: [이슈 #61](https://github.com/DDD-Community/DDD_14_TTADAK/issues/61), [client-architecture](../specs/client-architecture.md), [client-tooling](../specs/client-tooling.md)

## 목표

화면 이슈들이 공통으로 쓸 라우터, 라우트 가드, API 클라이언트, 인증 상태의 뼈대를 만든다.

1. TanStack Router 파일 기반 라우팅 세팅 (404·공통 에러 경계 포함)
2. `server/docs/api/openapi.yml` 기반 타입 안전한 API 클라이언트 구조 (TanStack Query)
3. `GET /members/me`로 로그인 필요/불필요 라우트 가드
4. me 정보 전역 상태 (zustand store 구조)

## 범위 밖

- 로그인 화면 UI, 실제 Google 로그인 연동
- 개별 화면 라우트

## 단계

- [x] 1. TanStack Router 세팅
  - [x] `@tanstack/react-router`, `@tanstack/router-plugin`, `@tanstack/react-router-devtools` 설치
  - [x] Vite 플러그인(`autoCodeSplitting`), `src/routes/` + `src/routeTree.gen.ts`
  - [x] `routes` 레이어 추가 (app → routes → pages → features → shared), lint 갱신
  - [x] `__root.tsx`(Outlet·404·에러 경계·devtools), `index.tsx` → `pages/home`
  - [x] 라우터 context에 `queryClient`
  - [x] 생성 파일을 prettier·oxlint·에디터에서 제외
  - [x] ADR 0007, spec 갱신
- [ ] 2. API 클라이언트 구조 설계
- [x] 3. `/members/me` 기반 라우트 가드 → [auth-route-guard-plan](2026-12-10-auth-route-guard-plan.md)에서 진행
- [ ] 4. me 전역 상태 store

## 검증 방법

- `pnpm verify`
- 브라우저에서 `/`, 없는 경로(404) 확인

## 진행 로그

- 2026-12-07: 파일 기반 라우팅, `src/routes/` 공식 기본 경로, pages 레이어 유지, router devtools 추가, 1단계에 404·에러 경계 포함으로 결정.
- 2026-12-07: 1단계 구현. 라우트 전용 컴포넌트는 `routes/-components/`에 둠(only-export-components). typecheck·lint·format·docs·build 통과, 브라우저에서 `/`·404·홈 이동 확인.
- 2026-12-07: Node 22.23.5에서 `pnpm verify` 전체 통과(테스트 9개). jsdom에 없는 `scrollTo`를 테스트 설정에서 빈 함수로 둠. 리뷰 반영: lint가 `routeTree.gen`을 routes 레이어로 보게 함, 에러 경계에서 Query 에러 경계도 reset.
- 2026-12-08: PR #91 리뷰 반영: `createAppRouter`가 `queryClient`를 주입받음, CI에 `routeTree.gen.ts` 최신 여부 검사 추가. 라우터 패키지 버전 통일 제안은 패키지별 버전 체계가 달라 적용하지 않음(모두 각자의 latest, `router-core`는 1.172.0 하나).
- 2026-12-08: PR #91 CI 실패 수정. `main`에 추가된 명세(#88)의 성공 응답 `example`이 봉투째라 mock 타입이 어긋났다. `unwrap-envelope.ts`가 예시에서도 `data`만 남기게 함.
- 2026-12-10: 3단계 라우트 가드는 이슈 #64 작업에서 구현([auth-route-guard-plan](2026-12-10-auth-route-guard-plan.md)).
