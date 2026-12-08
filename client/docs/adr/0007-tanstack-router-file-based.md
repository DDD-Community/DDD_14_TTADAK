# 0007. TanStack Router 파일 기반 라우팅과 routes 레이어

## 상태 (Status)

제안됨 (Proposed) — 2026-12-07. PR 리뷰에서 확정한다.

## 배경 (Context)

화면 이슈들이 공통으로 쓸 라우터와 라우트 가드가 필요했다([이슈 #61](https://github.com/DDD-Community/DDD_14_TTADAK/issues/61)). 서버 상태는 이미 TanStack Query가 맡고 있어서, loader·context로 Query와 바로 이어지고 경로·params·search까지 타입으로 검사하는 라우터가 필요했다. 라우트를 어디에 두느냐도 [ADR 0002](0002-client-folder-structure.md)의 레이어(`app → pages → features → shared`)와 맞춰야 했다.

## 결정 (Decision)

- **`@tanstack/react-router`의 파일 기반 라우팅**을 쓴다. `@tanstack/router-plugin`(Vite 플러그인, `autoCodeSplitting: true`)이 `src/routes/`를 읽어 `src/routeTree.gen.ts`를 만든다. 경로는 공식 기본값을 그대로 쓴다.
- 개발 도구로 `@tanstack/react-router-devtools`를 추가한다. 개발 빌드에만 들어간다.
- **`routes` 레이어**를 `app`과 `pages` 사이에 둔다. 의존 방향은 `app → routes → pages → features → shared`다.
  - 라우트 파일에는 라우트 설정(`beforeLoad`, `loader`, search 검증, 컴포넌트 연결)만 둔다. 화면은 `pages/`에서 가져온다.
  - 라우트에만 쓰는 작은 컴포넌트는 공식 colocation 규칙대로 `-` 접두사 폴더(`routes/-components/`)에 둔다. 라우트 트리에 들어가지 않는다.
- `routeTree.gen.ts`는 공식 FAQ대로 커밋한다(런타임 코드다). Prettier·oxlint에서 제외하고, VS Code에서는 읽기 전용으로 둔다.
- 라우터 context에 `queryClient`를 넣어 `beforeLoad`·`loader`에서 Query 캐시를 쓴다. 캐시는 Query가 맡으므로 `defaultPreloadStaleTime: 0`으로 둔다.
- 404·공통 에러 경계는 루트 라우트의 `notFoundComponent`·`errorComponent`로 둔다.

고려한 대안:

- **코드 기반 라우팅**(`createRoute`로 직접 트리 구성): 의존성이 하나 적고 생성 파일이 없으며 지금 레이어 구조에 그대로 맞는다. 하지만 코드 스플리팅을 라우트마다 직접 해야 하고, 공식 문서의 기본 방식이 아니어서 예제가 적다. 화면이 늘어날 것을 보고 파일 기반을 골랐다.
- **`src/app/routes/`에 두기**: lint 변경이 거의 없지만 공식 기본 경로와 달라 설정과 문서를 따로 맞춰야 한다.
- **화면을 routes 안에 함께 두고 `pages/` 없애기**: 공식 colocation 예시에 가장 가깝지만 ADR 0002의 레이어를 크게 바꿔야 한다.
- **React Router**: 널리 쓰이지만 params·search 타입 추론이 약하고 TanStack Query와의 연결을 직접 만들어야 한다.

## 결과 (Consequences)

- `Link`의 `to`, `useParams`, `useSearch`가 라우트 트리로 타입 검사된다. 없는 경로로 이동하면 타입 오류가 난다.
- 라우트 컴포넌트·에러·404·pending 컴포넌트가 자동으로 나뉘어 처음 받는 코드가 줄어든다. 루트 라우트는 나뉘지 않는다.
- `src/routes/`에 파일을 더하면 `pnpm dev`·`pnpm build`·`pnpm test` 때 `routeTree.gen.ts`가 다시 만들어진다. 바뀐 생성 파일도 함께 커밋한다. 빠뜨리면 CI가 typecheck나 `git diff --exit-code src/routeTree.gen.ts` 단계에서 실패한다.
- Vite 플러그인과 Babel 의존성이 dev 의존성으로 늘어난다.
- `ttadak/architecture` 규칙에 `routes` 레이어를 더했다. `pages`·`features`는 `routes`를 import할 수 없다.
