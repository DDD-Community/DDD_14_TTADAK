# 내 자료 (목록·이름 변경·삭제)

- 상태: 진행 중
- 담당: HaYeong
- 관련: [이슈 #65](https://github.com/DDD-Community/DDD_14_TTADAK/issues/65), [client-architecture](../specs/client-architecture.md), [client-ui-components](../specs/client-ui-components.md), [client-api](../specs/client-api.md)

## 목표

로그인 후 첫 화면(1.1) "내 자료"를 만든다. UI를 먼저 만들고, 그다음 API를 붙인다.

1. 자료 카드(페이지 전용, 순수 UI, 슬롯 방식)
2. 정렬 메뉴(최근 학습 순 기본, 최근 추가 순·이름 순)
3. 카드 ⋯ 메뉴: 이름 바꾸기, 삭제
4. 목록 API(무한 스크롤), 이름 바꾸기 API, 삭제 API 연결

간격·글자 크기는 시안을 눈대중으로 맞추고 조정은 HaYeong이 한다. 색·라운드는 토큰만 쓴다.

## 범위 밖

- 카드 버튼이 가는 화면(필사·회차 확정·실패 화면), [자료 넣기] 화면: 각 이슈에서 만든다. 이번에는 핸들러 자리만 둔다.
- 로그인 가드: #64.
- 자료 개수 상한(HOM-07), 휴지통(HOM-08): 미결정이라 넣지 않는다.
- 처리 중 카드 주기 재조회(폴링): 이번 범위에 넣지 않는다(12/11 결정). 처리 중 카드는 새로고침·재방문 때 바뀐다.
- 회차 카드와 함께 쓰는 Card 바탕 컨테이너(`shared/ui`): 만들지 않는다. 자료 카드는 바탕까지 페이지 안에 둔다. 회차 카드 작업 때 필요하면 그때 뺀다(12/11 결정).

## 사용할 API

생성 코드: `@/shared/api/generated/material`.

| 용도        | 함수·훅                               | 비고                                                                                                    |
| ----------- | ------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| 목록        | `listMaterials({ sort, page, size })` | `MaterialListResponse { content, page, size, totalElements, totalPages }`. sort 기본 `RECENTLY_STUDIED` |
| 이름 바꾸기 | `useUpdateMaterial`                   | body `{ title }`, 1–30자                                                                                |
| 삭제        | `useDeleteMaterial`                   |                                                                                                         |

카드 한 장은 `MaterialSummary`(`title`, `status`, `sectionCount`, `charCount`, `completedSectionCount`, `buttonState`, `lastStudiedAt`, `createdAt`)로 그린다.

## 컴포넌트 구조

```text
pages/home/
├─ HomePage.tsx                   제목·정렬 메뉴·[자료 넣기]·카드 그리드·빈 상태·무한 스크롤 감지
└─ components/
   ├─ MaterialCard.tsx            순수 UI. 슬롯만 배치한다
   ├─ MaterialCardItem.tsx        카드 내용(view) → 슬롯 요소(아이콘·버튼 모양·⋯ 메뉴)
   ├─ MaterialSortMenu.tsx        DropdownMenu type="radio" + "최근 학습 순 ⌄" 열기 버튼
   └─ RenameMaterialDialog.tsx    Dialog + Input(1–30자)
features/material/
├─ api/                           목록(useInfiniteQuery로 감쌈)·이름 바꾸기·삭제. 변경 뒤 목록 무효화
├─ model/material-card.ts         MaterialSummary → 카드 상태·문구, active 자료 고르기 (순수 함수, 테스트)
├─ model/material-sort.ts         정렬 선택지·기본값·URL 값 검사
└─ index.ts
shared/
├─ ui/InfiniteScrollTrigger.tsx   무한 스크롤 감지 요소 + 다음 페이지 로딩 표시 (새 공통 컴포넌트)
├─ lib/use-intersection.ts        IntersectionObserver 훅 (InfiniteScrollTrigger가 씀)
├─ api/pagination.ts              page·totalPages 응답의 다음 페이지 번호 계산
└─ lib/relative-time.ts           date-fns `intlFormatDistance` 감싸기 ("방금", "에 넣음")
```

공통 컴포넌트는 이미 있는 `shared/ui`를 쓴다: `DropdownMenu`(정렬·⋯ 메뉴), `MoreButton`, `ProgressBar`, `Button`, `Input`, `Dialog`, `dialog()`, `toast()`.

### MaterialCard (순수 UI)

API·서버 상태를 모른다. 부모가 상태에 따라 만든 요소를 슬롯으로 넘긴다.

```ts
type MaterialCardProps = {
  title: ReactNode; // 자료 이름
  meta?: ReactNode; // 제목 아래 작은 글씨: "4회차 · 12,400자" | "회차 나누는 중" | "나누지 못했어요"
  progress?: ReactNode; // 진행 막대 (<ProgressBar />). 없으면 자리만 비운다
  progressStartLabel?: ReactNode; // 막대 아래 왼쪽: "4회차 중 1회차 완료"
  progressEndLabel?: ReactNode; // 막대 아래 오른쪽: "2시간 전"
  action: ReactNode; // 아래 큰 버튼
  menu?: ReactNode; // 오른쪽 위 ⋯ 메뉴 (<DropdownMenu />)
  active?: boolean; // 주황 테두리
};
```

- 카드 높이는 그리드 안에서 같게 맞추고, 진행 막대·라벨·버튼은 아래에 붙인다(meta가 짧아도 버튼 위치가 같도록).
- DropdownMenu는 portal 없이 absolute로 뜨므로 카드에 `overflow-hidden`을 쓰지 않는다.

### 카드 상태 → 슬롯

`features/material/model/material-card.ts`의 `toMaterialCardView`가 `MaterialSummary`를 아래 상태의 글·값(`MaterialCardView`)으로 바꾸고, `MaterialCardItem`이 상태별 요소(아이콘·버튼 모양·메뉴)를 만들어 슬롯에 넣는다. 처리 중 카드의 빈 트랙은 스크린리더가 0%로 읽지 않게 장식(`aria-hidden`)으로 그린다.

| 상태      | 조건                           | meta                    | 진행 막대 | 왼쪽 라벨                             | 오른쪽 라벨                 | 버튼                                  | ⋯ 메뉴 |
| --------- | ------------------------------ | ----------------------- | --------- | ------------------------------------- | --------------------------- | ------------------------------------- | ------ |
| 시작 전   | CONFIRMED, `buttonState` START | `N회차 · X자`           | 0         | 아직 시작 전                          | `N일 전에 넣음` (createdAt) | 시작하기                              | 있음   |
| 진행 중   | CONFIRMED, CONTINUE            | `N회차 · X자`           | 완료/전체 | `N회차 중 K회차 완료`                 | lastStudiedAt 상대 시각     | 이어서 하기                           | 있음   |
| 모두 완료 | CONFIRMED, RESTART             | `N회차 · X자`           | 가득      | `N회차 모두 완료`                     | lastStudiedAt 상대 시각     | 다시 하기 (text)                      | 있음   |
| 처리 중   | EXTRACTING·SPLITTING·REFINING  | 스피너 + 회차 나누는 중 | 빈 트랙   | 1분쯤 걸려요. 다른 화면으로 가도 돼요 | -                           | 스피너 + 나누는 중 (비활성)           | 없음   |
| 실패      | FAILED                         | ! 나누지 못했어요       | 없음      | -                                     | -                           | 자세히 보기 → 실패 화면               | 있음   |
| 확정 전   | DRAFT                          | (미결)                  | (미결)    | (미결)                                | -                           | 회차 확인하기 → 회차 확정 화면 (임시) | 있음   |

버튼 모양: active 카드는 primary, 그 밖은 secondary, 다시 하기는 text.

### active 카드

`lastStudiedAt`이 가장 늦은 자료 하나에 준다. 정렬을 바꿔도 같은 카드다. 학습 기록이 있는 자료가 없으면 active 카드도 없다.
한계: 무한 스크롤로 아직 받지 않은 페이지는 보지 못한다. 기본 정렬(최근 학습 순)에서는 첫 카드라 문제없고, 다른 정렬에서는 받은 카드 중에서 고른다.

### 정렬

- 상태는 URL 검색 파라미터 `?sort=`에 둔다(새로고침·뒤로 가기에서 유지). 값은 `MaterialSort`, 기본값이면 생략한다. 라우트 `validateSearch`로 모르는 값은 기본값으로 바꾼다(주소창의 값은 그대로 남지만 화면은 기본 정렬). `routes/-components/HomeRoute.tsx`가 search를 읽어 HomePage에 `sort`·`onSortChange`로 넘기고, 바꿀 때는 `replace`로 기록을 쌓지 않는다.
- 정렬을 바꾸면 목록을 처음부터 다시 받는다(query key에 sort 포함).

### 목록 불러오기 (무한 스크롤)

- Orval 설정은 바꾸지 않는다. `features/material/api/`에서 생성 함수 `listMaterials`를 `useInfiniteQuery`로 감싼다.
  - `queryKey: [...getListMaterialsQueryKey({ sort }), 'infinite']`. 생성 key에 표시만 덧붙여 손으로 쓰지 않는다. 일반 목록 쿼리와 캐시 모양(`InfiniteData`)이 달라 key를 나눠야 한다.
  - `queryFn: ({ pageParam, signal }) => listMaterials({ sort, page: pageParam, size }, undefined, signal)`, `initialPageParam: 0`.
  - `getNextPageParam`은 `shared/api/pagination.ts`의 `getNextPage`(응답의 `page + 1 < totalPages`면 `page + 1`)를 쓴다. 같은 모양의 다른 목록 API도 그대로 쓴다.
  - 무효화는 `getListMaterialsQueryKey()`(`['/materials']`)로 한다. 앞부분이 같아 infinite 쿼리까지 함께 무효화된다.
- 무한 스크롤 감지는 공통 `InfiniteScrollTrigger`로 한다. 쿼리만 바꿔 다른 목록에서도 쓴다.

  ```ts
  type InfiniteScrollTriggerProps = {
    hasNextPage: boolean;
    isFetchingNextPage: boolean;
    fetchNextPage: () => unknown;
    rootMargin?: string; // 기본 '200px': 끝에 닿기 조금 전에 받는다
  };
  // <InfiniteScrollTrigger {...query} /> 처럼 useInfiniteQuery 결과를 그대로 넘긴다
  ```

  - 목록 끝에 놓는 빈 요소를 `use-intersection` 훅(`IntersectionObserver`, 새 의존성 없음)으로 보고, 보이면 `hasNextPage && !isFetchingNextPage`일 때 `fetchNextPage()`.
  - 받는 동안 `LoadingIndicator`를 보여 준다. 다음 페이지가 없으면 아무것도 그리지 않는다.
  - 테스트: jsdom에는 `IntersectionObserver`가 없어 테스트에서 mock한다. 공통 mock은 `src/test/`에 둔다.

- 첫 로딩은 그리드 자리에 `LoadingIndicator`.
- 조회 실패는 임시로 "자료를 불러오지 못했어요" + "다시 시도" 버튼(`refetch()`)만 둔다. 공통 `PageError`는 만들지 않는다(12/11 HaYeong).
- 정렬을 바꾸는 동안 이전 목록을 보여 준다(`keepPreviousData`). 그동안은 다음 페이지를 받지 않는다.

### 이름 바꾸기

- ⋯ → "이름 바꾸기" → `RenameMaterialDialog`(지금 이름을 채운 Input, `maxLength` 30, `showCount`).
- 앞뒤 공백을 뺀 값으로 검사한다. 빈 값: "이름을 입력해 주세요", 30자 초과(IME 조합 등으로 넘친 경우): "30자까지 쓸 수 있어요". 지금 이름과 같으면 저장 버튼 비활성.
- 저장 중 `confirmLoading`, 성공하면 닫고 목록 무효화(`getListMaterialsQueryKey()`). 실패하면 창을 열어 두고 서버 메시지를 오류로 보인다.

### 삭제

- ⋯ → "삭제"(destructive) → `dialog({ title: "자료를 삭제할까요?", description: "이 자료와 필사 기록이 모두 지워져요. 되돌릴 수 없어요.", confirmLabel: "삭제", destructive: true, onConfirm })`.
- `onConfirm`에서 삭제 API를 await한다. 성공하면 목록을 다시 받은 뒤 닫고 `toast({ message: "자료를 삭제했어요" })`. 실패하면 창을 열어 두고 경고 토스트(서버 메시지, 없으면 "자료를 삭제하지 못했어요").

### 빈 상태

목록이 비면 그리드 대신 "아직 넣은 자료가 없어요" + [자료 넣기] 버튼. 정렬 메뉴는 숨긴다.

### 상대 시각

이미 있는 date-fns(`^4.4.0`)의 `intlFormatDistance(date, now, { locale: 'ko', numeric: 'auto' })`를 쓴다. 브라우저 `Intl.RelativeTimeFormat`으로 단위를 골라 "30분 전", "어제", "그저께", "3일 전", "지난주", "2주 전", "지난달"을 만든다. 날짜가 바뀌면 시간 차이가 작아도 "어제"가 된다(달력 기준).

`shared/lib/relative-time.ts`에서 두 가지만 덧붙인다(`now` 인자, 단위 테스트).

- 1분 미만·미래 시각은 "방금"(date-fns는 "3초 전").
- 넣은 시각: "전"으로 끝나면 "에 넣음"("3일 전에 넣음"), 아니면 " 넣음"("어제 넣음", "지난주 넣음").

`formatDistance`는 "약 2시간 전", "1분 미만 전"처럼 나와 쓰지 않는다.

## 미결

- DRAFT 카드 모양과 문구: 시안에 없다. 임시로 "회차 확인하기" 버튼으로 회차 확정 화면에 보낸다. PM·디자이너 확인 필요.
- 처리 중 카드에서 삭제를 막을지: 시안에는 ⋯ 메뉴가 없어 숨겼다.
- 상대 시각: date-fns 기본 단위(달력 기준 "어제"·"그저께" 포함)를 그대로 써도 되는지 디자이너 확인.
- 삭제 확인 창 제목, 이름 오류 문구, 삭제 토스트 문구: 정책 문서에 없어 임시 문구.
- 자료 이름 최대 길이: 위키는 30자/50자로 어긋나지만 API(`UpdateMaterialBody`)가 30자라 30자로 한다.

## 단계

- [x] 1. `MaterialCard` + 상태별 슬롯을 mock 데이터로 그리기 (ui-preview 또는 HomePage에 고정 데이터)
- [x] 2. `MaterialSortMenu`, `?sort=` 라우트 연결 (그리드 레이아웃은 1단계에서 함. 빈 상태는 뒤로 미룸)
- [x] 3. `material-card.ts`·`relative-time.ts`·`pagination.ts`·`material-sort.ts` 테스트 먼저 → 구현. HomePage 고정 데이터도 `MaterialSummary` → `toMaterialCardView`로 그림
- [x] 4. `InfiniteScrollTrigger`·`use-intersection` + 테스트. `client-ui-components` 갱신. 공통 `PageError`는 이번에 만들지 않음(12/11 HaYeong)
- [x] 5. 목록 API(`useInfiniteQuery` 감싸기, `?sort=`) 연결, 첫 로딩·조회 실패, active 카드 표시. `client-api`에 무한 목록 key 규칙(생성 key + `'infinite'`) 추가
- [x] 6. 이름 바꾸기 (Dialog·검증·API)
- [x] 7. 삭제 (확인 창·토스트·API)
- [ ] 8. `pnpm verify`, 브라우저 확인(데스크톱·390px), 남길 내용(카드 상태→슬롯, `?sort=`, active 규칙, 상대 시각)을 새 spec `specs/my-materials.md`로 옮기고 이 plan 삭제

## 검증 방법

- `client/`에서 `pnpm verify`
- 상태 변환·상대 시각·다음 페이지 계산: 단위 테스트
- `InfiniteScrollTrigger`: 보이면 한 번만 부르고, 받는 중·다음 페이지 없음이면 부르지 않음
- `PageError`: 제목·설명·액션 클릭
- HomePage: MSW로 목록(상태 6종 섞기)·첫 로딩·조회 실패·빈 목록·정렬 변경·이름 바꾸기(빈 값·성공·실패)·삭제(성공·실패) 테스트
- 브라우저에서 카드 상태별 모양, 메뉴 키보드 조작, 무한 스크롤 확인

## 진행 로그

- 2026-12-11: plan 작성. active는 최근 학습한 1개, 목록은 무한 스크롤, Card 바탕은 페이지 안, DRAFT는 미결로 두고 "회차 확인하기"로 진행(HaYeong 결정).
- 2026-12-11: HaYeong 피드백 반영. 무한 스크롤 감지를 공통 `InfiniteScrollTrigger`로, 페이지 에러를 공통 `PageError`로 뺌. Orval 설정은 그대로 두고 `useInfiniteQuery`로 감쌈. 상대 시각은 date-fns `intlFormatDistance`. 처리 중 카드 폴링은 범위 밖.
- 2026-12-11: 1단계 완료. `MaterialCard`와 HomePage 고정 데이터(상태 6종 중 DRAFT 제외). 비활성 카드 버튼은 시안대로 secondary. active 카드의 주황 번짐 그림자는 토큰이 없어 넣지 않음(테두리만). 빈 상태·조회 실패는 HaYeong 요청으로 뒤로 미룸.
- 2026-12-11: 2·3단계 완료. 정렬 메뉴와 `?sort=`(HomeRoute가 search를 HomePage에 넘김), 상태 변환·active 고르기·상대 시각·다음 페이지 계산을 테스트 먼저 구현. 고정 데이터를 `MaterialSummary` 모양으로 바꿔 실제 변환 로직으로 그림. `pnpm verify` 통과(테스트 92개).
- 2026-12-11: 4단계 완료. 공통 `PageError`(루트 `ErrorPage` 교체 포함)는 HaYeong 요청으로 하지 않음. 조회 실패·빈 상태 화면은 계속 뒤로 미룸. `InfiniteScrollTrigger`는 받는 동안 관찰을 멈췄다가 다시 켜서, 화면보다 짧은 페이지에서도 이어 받는다.
- 2026-12-11: 5단계 완료. 목록 API를 `useMaterialList`(useInfiniteQuery)로 연결, 고정 데이터 삭제. 조회 실패·빈 상태는 문구만 둔 임시 화면. 날짜로 읽을 수 없는 `lastStudiedAt`은 active 고르기에서 건너뜀.
- 2026-12-11: 6단계 완료. `RenameMaterialDialog`(제목 "자료 이름 바꾸기", 저장 버튼, Enter 저장). 검증은 `validateMaterialTitle`, 변경 뒤 목록 무효화는 `useRenameMaterial`. 실패 시 서버 메시지, 메시지가 없으면 "이름을 바꾸지 못했어요".
- 2026-12-11: 7단계 완료. 삭제 확인 창·토스트·`useRemoveMaterial`. 실패 안내는 DialogHost가 하지 않아 경고 토스트로 함.
