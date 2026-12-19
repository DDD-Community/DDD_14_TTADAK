# Client 아키텍처

결정 배경은 [ADR 0002](../adr/0002-client-folder-structure.md), [ADR 0007](../adr/0007-tanstack-router-file-based.md) 참고.

## 폴더 구조

```text
src/
├─ main.tsx           진입점 (레이어 밖)
├─ index.css          Tailwind 진입 CSS
├─ routeTree.gen.ts   라우트 트리 (자동 생성, 레이어 밖. 커밋하되 고치지 않는다)
├─ app/               전역 Provider, 라우터 인스턴스(router.ts)
├─ routes/            파일 기반 라우트 정의 (TanStack Router)
│  ├─ __root.tsx      루트 레이아웃·404·에러 경계
│  ├─ _authenticated/ 로그인이 필요한 화면. route.tsx의 beforeLoad가 가드다
│  │  ├─ home.tsx     `/home` 내 자료
│  │  ├─ upload.tsx   `/upload` 자료 넣기
│  │  ├─ materials.$materialId.split.tsx  `/materials/$materialId/split` 회차 나누기
│  │  ├─ materials.$materialId.index.tsx  `/materials/$materialId` 회차 목록
│  │  └─ materials.$materialId.sections.$sectionId.trace.tsx  `/materials/$materialId/sections/$sectionId/trace` 따라 쓰기
│  ├─ index.tsx       `/` 시작 화면 (공개, 로그인했으면 `/home`으로 보냄)
│  ├─ sample/trace.tsx `/sample/trace` 샘플 따라 쓰기 체험 (공개)
│  ├─ sample/blank.tsx `/sample/blank` 샘플 빈칸 필사 체험 (공개)
│  ├─ sample/recall.tsx `/sample/recall` 샘플 백지 필사 체험 (공개)
│  ├─ login/          `/login` (공개)
│  └─ -components/    라우트에서만 쓰는 컴포넌트 (`-` 접두사는 라우트 트리에서 빠진다)
├─ pages/             라우트 단위 화면. features를 조립한다
│  └─ <name>/         <Name>Page.tsx + 이 페이지에서만 쓰는 하위 컴포넌트
├─ features/          기능 단위 UI·훅·API·상태
│  └─ <name>/         components/ hooks/ api/ store/ lib/(순수 함수) index.ts
├─ shared/            도메인과 무관한 공용 코드
│  ├─ api/            API 클라이언트(client.ts)와 openapi 생성 코드(generated/) → client-api
│  ├─ assets/         Figma·디자이너 정리본의 공용 SVG (로고, 아이콘)
│  ├─ lib/            cn, query-client 등
│  └─ ui/             공용 UI 컴포넌트 (Button, Input, Dialog, Toast 등)
└─ test/              테스트 공용 설정 (레이어 밖)
```

## 레이어와 의존 방향

의존 방향은 `app → routes → pages → features → shared`이다. 같은 레이어나 아래 레이어만 import할 수 있다. 단, feature끼리는 import하지 않는다.

| 레이어     | 책임                                 | import할 수 있는 레이어                    |
| ---------- | ------------------------------------ | ------------------------------------------ |
| `app`      | 진입, 전역 Provider, 라우터 인스턴스 | app, routes, pages, features, shared       |
| `routes`   | 라우트 정의(경로, 가드, loader)      | routes, pages, features, shared            |
| `pages`    | 라우트 단위 화면. features를 조립    | pages, features, shared                    |
| `features` | 기능 단위 UI, 훅, API 호출, 상태     | 자기 feature, shared (다른 feature는 금지) |
| `shared`   | 공용 코드 (생성된 API 코드 포함)     | shared                                     |

## 라우트 규칙

- 라우트 파일 이름은 TanStack Router [파일 이름 규칙](https://tanstack.com/router/latest/docs/framework/react/routing/file-naming-conventions)을 따른다(`$param`, `_pathless`, `(group)`, `route.tsx`).
- 라우트 파일에는 `export const Route = createFileRoute(...)({...})`만 둔다. 화면은 `pages/`에서 가져와 `component`에 연결한다. 라우트 파일에 컴포넌트를 함께 두면 lint(`react/only-export-components`)가 막으니 `-components/`로 옮긴다.
- 라우터 context에는 `queryClient`가 있다. `beforeLoad`·`loader`에서 `context.queryClient`로 Query 캐시를 쓴다. 테스트는 `createAppRouter`에 새 `QueryClient`를 넣어 캐시를 격리한다.
- 로그인이 필요한 화면은 `routes/_authenticated/` 아래에 둔다. pathless 레이아웃 `_authenticated/route.tsx`의 `beforeLoad`가 `features/auth`의 `ensureSignedIn`으로 확인하고, 로그인하지 않았으면 `/login?redirect=<원래 주소>`로 보낸다. 공개 화면은 이 폴더 밖에 둔다.
- `/login`의 `redirect`는 `validateSearch`에서 `shared/lib/safe-redirect`의 `toSafeRedirect`로 앱 안의 경로만 남긴다. 라우터는 `validateSearch`가 돌려준 값을 원래 search 위에 덮어쓰므로, 버릴 키는 빼지 말고 `undefined`로 돌려준다. 로그인에 성공하면 `redirect`로, 없으면 `/`로 간다. 로그인한 사용자가 `/login`에 들어오면 `beforeLoad`가 `/`로 보낸다. 로그인 확인이 실패하면 로그인 화면을 보여 준다.
- 없는 경로는 루트의 `notFoundComponent`(`pages/not-found`), 처리하지 못한 에러는 루트의 `errorComponent`(`pages/error`)가 보여 준다.

## feature 규칙

- 밖에서는 `@/features/<name>`(`index.ts`)으로 공개된 것만 import한다.
- feature 안에서는 자기 내부 파일을 `@/features/<name>/...`로 import해도 된다.
- 두 feature가 함께 쓰는 코드는 `shared/`로 옮긴다. 두 feature를 함께 보여 주는 화면은 `pages/`에서 조립한다.
- 서버 상태는 TanStack Query(`api/`), 클라이언트 상태는 zustand(`store/`)에 둔다. 서버 데이터를 zustand에 복사하지 않는다.
- API 호출 코드는 `shared/api/generated/`에 생성된다. feature의 `api/`는 생성 훅·옵션을 감싸 캐시 정책과 무효화를 정한다([client-api](client-api.md)).

## 강제 방식

| 규칙                                                           | 검사                                             |
| -------------------------------------------------------------- | ------------------------------------------------ |
| 레이어 역방향 import 금지 (`export ... from`, `import()` 포함) | `ttadak/architecture` (`lint-plugins/ttadak.js`) |
| feature 간 import 금지                                         | `ttadak/architecture`                            |
| 다른 feature 내부 파일 import 금지                             | `ttadak/architecture`                            |
| 상위 상대경로(`../`) import 금지                               | `no-restricted-imports`                          |
| 순환 의존 금지                                                 | `import/no-cycle`                                |

## 변경 이력

- 2026-12-16: `/`를 공개 시작 화면으로, 내 자료를 `/home`으로 옮김. 샘플 체험 `/sample/trace` 추가. 로그인 뒤 기본 이동과 로그인한 사용자의 `/login`은 `/home`으로 간다(#284).
- 2026-12-15: 자료 넣기·회차 나누기·따라 쓰기를 로그인 가드 아래로 옮김. 따라 쓰기 경로를 `/sections/$sectionId/trace`에서 `/materials/$materialId/sections/$sectionId/trace`로 바꿈.
- 2026-12-14: 회차 목록 라우트(`/materials/$materialId`) 추가. feature 폴더 목록에 순수 함수용 `lib/`를 적음.
- 2026-12-14: 로그인한 사용자가 `/login`에 들어오면 `/`로 보냄.
- 2026-12-10: 로그인 가드 추가. 로그인이 필요한 라우트는 `routes/_authenticated/` 아래에 두고, `/login?redirect=`로 원래 화면에 돌아간다.
- 2026-12-10: feature의 zustand store 폴더 이름을 `model/`에서 `store/`로 바꿈. 첫 feature `auth` 추가 ([ADR 0009](../adr/0009-google-login.md)).
- 2026-12-08: `shared/api/` 추가. `shared/lib/api.ts`를 `shared/api/client.ts`로 옮김 ([ADR 0008](../adr/0008-api-client-orval.md)).
- 2026-12-07: `routes` 레이어와 `src/routeTree.gen.ts` 추가, TanStack Router 파일 기반 라우팅 도입. ([ADR 0007](../adr/0007-tanstack-router-file-based.md))
- 2026-11-22: 최초 작성. `src/lib/*`를 `src/shared/lib/*`로 옮겼다. ([ADR 0002](../adr/0002-client-folder-structure.md))
