# 0008. OpenAPI 스펙으로 API 클라이언트 생성 (Orval)

## 상태 (Status)

제안됨 (Proposed) — 2026-12-08. PR 리뷰에서 확정한다.

## 배경 (Context)

화면 작업을 시작하기 전에 서버 API를 부르는 방식을 정해야 했다. 서버는 `server/docs/api/openapi.yml`에 API 계약을 적어 두었다. client가 요청·응답 타입을 따로 쓰면 두 스키마가 서로 달라질 수 있다. API는 23개이고 모두 TanStack Query로 부를 예정이라, 요청 함수와 query key·옵션을 손으로 쓰면 반복이 많다.

서버는 모든 응답을 `{ result, data, error }` 봉투에 담는다. 스펙은 이를 `allOf: [ApiResponse, { data }]`로 적어서, 그대로 생성하면 반환 타입이 `ApiResponse & { data?: X }`가 되고 `data`가 optional이 된다.

## 결정 (Decision)

- 서버의 `openapi.yml`을 API 계약의 기준으로 둔다. 서버와 client가 각자 스키마를 관리해서 서로 달라지는 일을 막는다.
- **Orval**로 API 함수, TanStack Query 훅, 스키마 타입, MSW 핸들러를 생성한다. 타입과 반복적인 호출 코드를 자동으로 만들 수 있고 TanStack Query 연동도 지원한다.
- 생성 파일(`src/shared/api/generated/`)은 커밋하지 않고 직접 고치지도 않는다. `install`·`dev`·`typecheck`·`test`·`build` 때 스펙에서 다시 만든다. 쿼리 옵션과 캐시 무효화는 feature 코드에서 생성 함수(`get*QueryOptions`, `get*QueryKey`)를 감싸 관리한다. 생성의 편의와 앱별 캐시 정책의 유연함을 함께 얻는다.
- 응답 봉투는 생성 전에 Orval input transformer로 스펙에서 벗기고, 런타임에서는 mutator(`apiClient`)가 `data`를 꺼낸다. 실패는 `ApiRequestError`로 던진다. 서버 파일은 고치지 않는다.
- 생성된 MSW 핸들러는 생성 후 훅에서 다시 봉투로 감싼다. mock도 실제 서버와 같은 모양으로 응답해야 mutator를 거친 테스트가 실제와 같다.
- Orval 버전은 고정하고, 올린 뒤에는 생성 결과를 확인한다. 유지보수는 활발하지만 배포가 잦아서 변경 영향을 살펴야 한다.
- axios 인스턴스와 mutator를 `src/shared/lib/api.ts`에서 `src/shared/api/client.ts`로 옮겨 생성 코드와 한곳에 둔다.
- 새 의존성: `orval`(dev, 8.52.0 고정), `@faker-js/faker`(dev, MSW mock 데이터).

고려한 대안:

- **생성 코드를 커밋하고 CI에서 재생성 결과와 비교**: API 변화가 PR diff에 보이고 `main`의 client 빌드가 서버 변경에 흔들리지 않는다. 하지만 FE·BE CI를 분리하면 커밋한 코드가 스펙보다 뒤처지고, 갱신을 챙기는 훅과 검사가 따로 필요해 선택하지 않았다.
- **커밋하고 스펙이 바뀌면 동기화 PR을 자동 생성**: 서버 변경이 별도 PR로 드러나지만 워크플로와 토큰 설정이 필요하다. 배포한 client가 서버 변경에 영향받지 않아야 하는 시점에 다시 검토한다.
- **`openapi-typescript` + `openapi-fetch` + `openapi-react-query`**: 스키마 기반 타입 안전성을 주지만, Orval처럼 API 훅 전체를 생성하는 흐름과는 다르다. 생성 훅을 바로 쓰는 쪽이 이번 목표에 더 맞아 선택하지 않았다.
- **타입 요청 함수와 TanStack Query `queryOptions`를 직접 조합**: query key와 캐시 동작을 세밀하게 통제할 수 있지만, 요청 함수와 옵션을 직접 쓰고 유지해야 한다. 먼저 코드 생성으로 반복 작업을 줄이기로 했다.
- **봉투를 그대로 두고 쓸 때마다 꺼내기**: 생성 결과가 스펙과 그대로 같지만, 모든 호출에서 `res.data?.`와 `undefined` 처리가 필요하다.
- **MSW 핸들러를 생성하지 않고 손으로 쓰기**: 의존성(faker)이 줄지만 API마다 핸들러를 써야 한다. 서버가 아직 없는 화면도 mock으로 개발할 수 있게 생성하기로 했다.

## 결과 (Consequences)

- 항상 지금 스펙으로 생성하므로 생성 코드가 뒤처지지 않는다. 대신 API 변화는 PR diff에 보이지 않는다.
- FE·BE CI는 분리되어 있어 `openapi.yml`만 바꾼 서버 PR에서는 client CI가 돌지 않는다. 호환되지 않는 변경은 client 코드를 고치지 않았어도 다음 client CI나 빌드에서 실패로 드러난다.
- 빌드·배포 환경이 `server/docs/api/openapi.yml`을 읽을 수 있어야 한다.
- 스펙의 타입 품질이 그대로 client 타입이 된다. 지금 스펙은 `required`가 적어 응답 필드가 대부분 optional이다. 서버 스펙을 고치면 client도 좋아진다.
- 봉투 처리를 transformer·mutator·mock 후처리 세 곳이 나눠 맡는다. Orval이 핸들러 모양을 바꾸면 후처리가 생성을 실패시키므로, 버전을 올릴 때 패턴을 고쳐야 할 수 있다.
- Orval 8은 Node 22.18 이상이 필요하다.
- 인증 헤더와 401 재발급은 auth store 작업에서 `client.ts`의 인터셉터로 붙인다.
