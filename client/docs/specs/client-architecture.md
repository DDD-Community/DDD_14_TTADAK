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
│  ├─ index.tsx       `/`
│  └─ -components/    라우트에서만 쓰는 컴포넌트 (`-` 접두사는 라우트 트리에서 빠진다)
├─ pages/             라우트 단위 화면. features를 조립한다
│  └─ <name>/         <Name>Page.tsx + 이 페이지에서만 쓰는 하위 컴포넌트
├─ features/          기능 단위 UI·훅·API·상태
│  └─ <name>/         components/ hooks/ api/ store/ index.ts
├─ shared/            도메인과 무관한 공용 코드
│  ├─ api/            API 클라이언트(client.ts)와 openapi 생성 코드(generated/) → client-api
│  ├─ lib/            cn, query-client 등
│  └─ ui/             공용 UI 컴포넌트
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

- 2026-12-10: feature의 zustand store 폴더 이름을 `model/`에서 `store/`로 바꿈. 첫 feature `auth` 추가 ([ADR 0009](../adr/0009-google-login.md)).
- 2026-12-08: `shared/api/` 추가. `shared/lib/api.ts`를 `shared/api/client.ts`로 옮김 ([ADR 0008](../adr/0008-api-client-orval.md)).
- 2026-12-07: `routes` 레이어와 `src/routeTree.gen.ts` 추가, TanStack Router 파일 기반 라우팅 도입. ([ADR 0007](../adr/0007-tanstack-router-file-based.md))
- 2026-11-22: 최초 작성. `src/lib/*`를 `src/shared/lib/*`로 옮겼다. ([ADR 0002](../adr/0002-client-folder-structure.md))
