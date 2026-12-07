# OpenAPI 기반 API 클라이언트 (Orval)

- 상태: 진행 중
- 담당: HaYeong
- 관련: [이슈 #61](https://github.com/DDD-Community/DDD_14_TTADAK/issues/61), [client-tooling](../specs/client-tooling.md), [client-architecture](../specs/client-architecture.md)

## 목표

`server/docs/api/openapi.yml`을 API 계약의 기준으로 두고, Orval로 타입·API 함수·TanStack Query 훅·MSW 핸들러를 생성한다.

## 결정

- 서버 응답 봉투(`{ result, data, error }`)는 생성 전에 Orval input transformer로 벗긴다. mutator가 `data`만 돌려주고, 실패는 `ApiRequestError`로 던진다.
- 생성 파일은 `src/shared/api/generated/`(tags-split)에 두고 커밋한다. 직접 고치지 않는다. 생성 직후 Prettier로 정리하고, oxlint·lefthook lint에서는 뺀다.
- axios 인스턴스와 mutator는 `src/shared/lib/api.ts`에서 `src/shared/api/`로 옮긴다.
- 쿼리 옵션·캐시 무효화는 `features/*/api`에서 생성 함수(`get*QueryOptions`, `get*QueryKey`)를 감싸 관리한다.
- Orval 버전은 고정(`8.52.0`)하고, 올린 뒤 생성 결과 diff를 확인한다.
- MSW 핸들러도 생성한다(`@faker-js/faker`). 생성 후 훅(`orval/wrap-mock-envelope.ts`)이 응답을 봉투로 다시 감싼다.
- CI에 `pnpm api:check`를 추가하고 `server/docs/api/openapi.yml` 변경에도 client CI가 돌게 한다.

## 범위 밖

- 액세스 토큰 주입·401 재발급 (3·4단계에서 auth store와 함께)
- `/members/me` 라우트 가드

## 단계

- [x] 1. Orval·faker 설치 (버전 고정)
- [x] 2. `shared/api/` 이동: axios 인스턴스, mutator(`apiClient`), `ApiRequestError`
- [x] 3. `orval.config.ts`: transformer(봉투 제거), tags-split, react-query, msw
- [x] 4. `pnpm api:generate`, 생성 파일 lint·format 제외
- [x] 5. 테스트: transformer, mutator(성공·에러 봉투·네트워크 오류)
- [x] 6. ADR, spec(tooling·architecture) 갱신
- [x] 7. `pnpm verify`

## 검증 방법

- `pnpm api:generate` 후 `git diff`가 없는지(생성 결과가 커밋과 같음)
- `pnpm verify`

## 진행 로그

- 2026-12-08: 라우터 작업(`chore/app-foundation`)과 파일 충돌을 피하려고 별도 worktree·브랜치 `chore/api-client`에서 진행.
- 2026-12-08: 구현. POST가 useQuery로 생성되던 설정(`useQuery: true`)을 빼서 GET만 query, 나머지는 mutation으로 생성. mutator는 봉투가 아닌 응답을 계약 위반(UNKNOWN_ERROR)으로 던짐. 생성 결과가 실행마다 같은지 확인. ADR 번호는 라우터 작업(0007)과 겹치지 않게 0008. `pnpm verify`·`docs:check` 통과(Node 22.23.5).
- 2026-12-08: 서버 오류 처리를 `src/shared/api/error.ts`로 분리. 주석 규칙(`docs/rules/code-comments.md`)을 추가하고 이번 변경의 주석을 규칙에 맞게 줄임.
- 2026-12-08: 서브에이전트 리뷰 [필수] 0, [권장] 7. 6개 반영(요청 취소 CANCELED, 봉투 판별을 result 값으로, mock 감싸기를 핸들러 수로 검증, engines `>=22.18.0`, AGENTS에 `api:check`, lefthook 따옴표 원복). json 외 미디어 타입은 지금 스펙에 없어 spec에 주의만 적음.
