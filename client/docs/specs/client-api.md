# Client API 클라이언트

서버 API를 부르는 방법이다. 결정 배경은 [ADR 0008](../adr/0008-api-client-orval.md)에 있다.

## 계약의 기준

- 서버의 `server/docs/api/openapi.yml`이 API 계약의 기준이다. client는 스키마를 따로 관리하지 않는다.
- Orval이 이 스펙으로 타입, API 함수, TanStack Query 훅, MSW 핸들러를 만든다. 설정은 `orval.config.ts`에 있다.
- 생성 코드(`src/shared/api/generated/`)는 **커밋하지 않는다**. `pnpm install`, `dev`, `typecheck`, `test`, `build`가 실행 전에 지금 체크아웃된 스펙으로 다시 생성한다.
- 서버 PR은 `openapi.yml`만 바꾸면 되고, client CI는 그 변경만으로는 돌지 않는다(FE·BE CI 분리). 스펙과 맞지 않는 client 코드는 다음 client CI의 타입 검사·테스트·빌드에서 드러난다.
- `git pull` 뒤에 에디터 타입이 예전 것이면 `pnpm api:generate`를 실행한다.
- 빌드·배포 환경은 `client/`뿐 아니라 `server/docs/api/openapi.yml`도 체크아웃해야 한다.

## 구조

```text
client/
├─ orval.config.ts              Orval 설정
├─ orval/
│  ├─ unwrap-envelope.ts        생성 전: 스펙의 성공 응답에서 서버 봉투를 벗긴다
│  └─ wrap-mock-envelope.ts     생성 후: MSW 핸들러 응답을 서버 봉투로 다시 감싼다
└─ src/shared/api/
   ├─ client.ts                 axios 인스턴스(api), mutator(apiClient)
   ├─ auth-interceptors.ts      인증 헤더·401 재발급 인터셉터 등록(registerAuthHandlers)
   ├─ error.ts                  ApiRequestError, 서버 오류·네트워크 오류 변환
   └─ generated/                자동 생성(커밋 안 함). 직접 고치지 않는다
      ├─ <tag>/<tag>.ts         API 함수, 훅, query key·options 함수
      ├─ <tag>/<tag>.msw.ts     MSW 핸들러, 응답 mock 함수
      └─ model/                 스키마 타입
```

`<tag>`는 openapi의 tag(`auth`, `member`, `material`, `session`, `transcription`)다.

## 응답과 오류

서버는 모든 응답을 `{ result, data, error }` 봉투에 담는다. client 코드는 봉투를 보지 않는다. 생성할 때 성공 응답의 스키마와 예시(`example`, `examples`)에서 `data`만 남긴다.

| 상황                                 | 결과                                                                     |
| ------------------------------------ | ------------------------------------------------------------------------ |
| `result: 'SUCCESS'`                  | `data`만 돌려준다. 데이터가 없는 API는 `void`                            |
| `result: 'ERROR'` (HTTP status 무관) | `ApiRequestError`(`status`, `code`, `message`, `fieldErrors`)            |
| 봉투가 아닌 응답(502 HTML 등)        | `ApiRequestError`, `code: 'UNKNOWN_ERROR'`, HTTP status                  |
| 응답 없음                            | `ApiRequestError`, `status: 0`, `code: 'NETWORK_ERROR'` 또는 `'TIMEOUT'` |
| 요청 취소(`AbortSignal`)             | `ApiRequestError`, `status: 0`, `code: 'CANCELED'`                       |

- 오류 분기는 서버 `code`로 한다. 예: `error.code === 'AUTH_INVALID_SOCIAL_TOKEN'`이면 로그인 실패를 안내한다.
- 생성된 훅의 `error` 타입은 `ApiRequestError`다. 밖에서 받은 값은 `isApiRequestError()`로 좁힌다. 둘 다 `@/shared/api/error`에 있다.

## 쓰는 법

생성 코드는 `shared/`에 있으므로 어느 레이어에서나 import할 수 있다. 쿼리 옵션과 캐시 무효화는 생성 파일이 아니라 feature 코드가 정한다.

| 하려는 것                                   | 쓰는 것                                                                     |
| ------------------------------------------- | --------------------------------------------------------------------------- |
| 화면에서 바로 조회·변경                     | 생성 훅 (`useGetMyProfile()`, `useUpdateMaterial()`)                        |
| 캐시 정책(staleTime 등)을 정해 재사용       | `features/<name>/api/`에서 생성 훅이나 `get*QueryOptions()`를 감싼다        |
| 라우터 loader·`queryClient`에서 조회        | `get*QueryOptions()` + `queryClient.ensureQueryData()`                      |
| 변경 뒤 캐시 무효화                         | `features/<name>/api/`의 mutation `onSuccess`에서 `get*QueryKey()`로 무효화 |
| 생성되지 않는 요청(스펙에 없는 외부 API 등) | `@/shared/api/client`의 `api` 인스턴스                                      |

- `axios`를 직접 import하지 않는다. lint(`no-restricted-imports`)가 막는다.
- query key는 손으로 쓰지 않고 `get*QueryKey()`를 쓴다.

### 무한 목록

Orval 설정은 그대로 두고, 생성 함수를 `features/<name>/api/`에서 `useInfiniteQuery`로 감싼다. 예: `features/material/api/material-list.ts`.

- query key: 생성 key 뒤에 `'infinite'`를 붙인다(`[...getListMaterialsQueryKey({ sort }), 'infinite']`). 일반 쿼리와 캐시 모양(`InfiniteData`)이 달라 나누고, 앞부분이 같아 `getListMaterialsQueryKey()`로 함께 무효화된다.
- `queryFn`의 `signal`은 생성 함수의 세 번째 인자로 넘긴다(`listMaterials(params, undefined, signal)`).
- `getNextPageParam`은 `@/shared/api/pagination`의 `getNextPage`(`page`는 1부터, 응답의 `hasNext`가 true면 다음 번호)를 쓴다.
- 화면에서는 목록 끝에 `<InfiniteScrollTrigger />`(`@/shared/ui`)를 둔다.
- 테스트는 `@/test/render`의 `renderWithProviders`(QueryClient·DialogHost·Toaster)로 그린다.

## 테스트 (MSW)

- 생성된 `get*MockHandler()`는 실제 서버처럼 봉투로 응답한다. 기본 응답은 스펙 예시와 faker로 만든 값이라 테스트 기대값으로 쓰지 않는다. 기대값이 필요하면 인자로 응답을 넘긴다.

```ts
server.use(getGetMyProfileMockHandler({ memberId: 1, email: 'user@example.com' }));
```

- 오류 응답은 생성 핸들러가 만들지 않는다. 테스트에서 `http.get(...)`으로 봉투를 직접 응답한다.

## Orval 버전

- `package.json`에 정확한 버전으로 고정한다(`^` 없이).
- 생성 코드는 git에 없으므로, 올릴 때는 올리기 전 결과를 따로 복사해 두고 `pnpm api:generate` 후 비교한다. `orval/wrap-mock-envelope.ts`가 감싸지 못한 핸들러를 만나면 생성이 실패하니, 그때는 패턴을 고친다.
- Orval은 Node 22.18 이상이 필요하다.
- 봉투 처리는 `application/json` 응답만 대상으로 한다. 서버가 다른 미디어 타입(`*/*` 등)으로 성공 응답을 적기 시작하면 `orval/unwrap-envelope.ts`를 함께 고친다.

## 인증

결정 배경은 [ADR 0009](../adr/0009-google-login.md)에 있다.

- 앱 시작 때 `features/auth`의 `setupAuthSession`이 `auth-interceptors.ts`의 `registerAuthHandlers`로 `api` 인터셉터를 붙인다(`src/app/App.tsx`). 생성된 API 함수는 모두 `api`로 요청하므로 모든 API 호출에 적용된다.
- 액세스 토큰이 있으면 상대 경로 요청에 모두 `Authorization: Bearer <토큰>`을 붙인다. 로그인처럼 인증이 필요 없는 요청에도 붙인다. 서버가 공개 경로의 토큰은 읽지 않기 때문이다. 절대 URL(다른 호스트일 수 있는 요청)에는 붙이지 않는다.
- 401이고 서버 code가 `DEFAULT_UNAUTHENTICATED`(액세스 토큰 없음·무효)일 때만 리프레시 토큰으로 재발급하고 원래 요청을 한 번만 다시 보낸다. 로그인 실패(`AUTH_INVALID_SOCIAL_TOKEN`)나 재발급 실패(`AUTH_INVALID_REFRESH_TOKEN`) 같은 다른 401은 그대로 던진다. 그래서 공개 API 목록을 client에서 관리하지 않는다.
- 동시에 난 401은 재발급 한 번을 함께 기다린다.
- 재발급 전에 localStorage를 다시 읽는다. 실패한 요청을 보낸 뒤 토큰이 이미 바뀌었으면(이 탭의 재발급이나 다른 탭) 재발급 없이 지금 토큰으로 다시 보낸다.
- 재발급이 `AUTH_INVALID_REFRESH_TOKEN`이고 그사이 다른 탭이 토큰을 바꾸지 않았으면 토큰과 Query 캐시를 지우고 세션 만료로 처리한다. 네트워크 오류 등 다른 실패면 토큰을 남기고 원래 401을 그대로 던진다.
- 다른 탭에서 로그아웃해 저장소의 토큰이 비었으면 재발급하지 않고 세션 만료로 처리한다.
- 세션 만료면 `App.tsx`가 `router.invalidate()`로 현재 라우트의 가드를 다시 돌린다. 로그인이 필요한 화면이면 가드가 지금 주소를 `redirect`에 담아 `/login`으로 보내고, 공개 화면이면 그대로 둔다. 가드는 [client-architecture](client-architecture.md#라우트-규칙)에 있다.
- 토큰은 `features/auth/store/authStore.ts`(zustand, localStorage `ttadak-auth`)에 있다.

## 변경 이력

- 2026-12-11: 오류 분기 예시를 `AUTH_INVALID_SOCIAL_TOKEN`으로 바꿈. 서버가 첫 로그인 때 바로 가입시켜 `MEMBER_NOT_REGISTERED`가 없어짐.
- 2026-12-10: 세션 만료 때 `/login`으로 바로 보내지 않고 라우트 가드를 다시 돌려 `redirect`와 함께 보내도록 바꿈.
- 2026-12-10: 인증 헤더와 401 재발급 추가. 헤더는 상대 경로 요청에 모두 붙이고, 재발급은 서버 code로 판단 ([ADR 0009](../adr/0009-google-login.md)).
- 2026-12-08: 최초 작성. Orval로 API 클라이언트 생성, `src/shared/lib/api.ts`를 `src/shared/api/client.ts`로 옮김 ([ADR 0008](../adr/0008-api-client-orval.md)).
- 2026-12-08: 성공 응답의 예시에서도 `data`만 남기도록 함.
- 2026-12-11: 무한 목록(`useInfiniteQuery` 감싸기) 규칙 추가 (#65).
- 2026-12-13: 페이지 응답을 `totalPages`에서 `hasNext`로 바꾼 서버 계약(#192) 반영.
