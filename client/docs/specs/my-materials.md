# 내 자료 (홈)

로그인 후 첫 화면(`/`). 내 자료 목록을 카드로 보여 주고, 정렬·이름 바꾸기·삭제를 한다. 관련: [이슈 #65](https://github.com/DDD-Community/DDD_14_TTADAK/issues/65), [client-api](client-api.md), [client-ui-components](client-ui-components.md).

## HaYeong 확인 필요

구현은 끝났지만 사람이 정해야 하거나 눈으로 맞춰야 하는 것들이다. 정해지면 이 절에서 지우고 아래 본문을 고친다.

- **간격·글자 크기:** 시안을 눈대중으로 맞췄다(`MaterialCard.tsx`, `HomePage.tsx`). 조정 필요.
- **빈 화면의 "샘플로 먼저 체험하기":** 위키(HOM-01)에는 있지만 시안에 없고 갈 화면이 없어 넣지 않았다. PM 확인 필요.
- **임시 문구:** 삭제 확인 창("자료를 삭제할까요?" / "이 자료와 필사 기록이 모두 지워져요. 되돌릴 수 없어요."), 삭제 토스트("자료를 삭제했어요"), 실패 토스트("자료를 삭제하지 못했어요"), 이름 창 제목("자료 이름 바꾸기"), 이름 오류("이름을 입력해 주세요", "30자까지 쓸 수 있어요"). 정책 문서에 없다.
- **DRAFT(확정 전) 카드:** 시안에 없다. API 계약의 "확정하기" 버튼만 둔다. 회차 수·글자 수를 보일지 PM·디자이너 확인 필요.
- **처리 중 카드의 ⋯ 메뉴:** 시안에 없어 숨겼다. 그래서 처리 중 자료는 삭제할 수 없다.
- **상대 시각 표현:** date-fns 기본 단위라 날짜가 바뀌면 "어제", "그저께", "지난주"처럼 달력 기준으로 나온다. 디자이너 확인 필요.
- **active 카드 강조:** 시안의 주황 번짐 그림자는 토큰이 없어 넣지 않았다(테두리와 주 버튼만).
- **색 대비:** 처리 중 meta의 `text-brand`(약 2.3:1), 오른쪽 라벨의 `text-tertiary`(약 2.8:1)가 WCAG AA(4.5:1)에 못 미친다. 디자이너 확인 필요.
- **카드 클릭 동작:** 카드 클릭은 고르기만 한다. 위키([홈 정책](../../../wiki/docs/policy/home.md))는 카드와 버튼 모두 회차 목록으로 간다고 되어 있어(12/11 PM 결정) PM 확인과 위키 갱신이 필요하다.
- **카드 버튼 동작:** 확정한 자료의 시작하기·이어서 하기·다시 하기는 그 자료의 회차 목록(`/materials/$materialId`)으로 간다. 실패(자세히 보기)·확정 전(확정하기) 카드는 회차 나누기(`/materials/$materialId/split`)로 간다(HOM-06). 처리 중 버튼은 눌리지 않는다.
- **처리 중 카드 갱신:** 주기 재조회(폴링)를 하지 않는다. 새로고침·재방문 때 바뀐다.
- **자료 이름 최대 길이:** 위키는 30자/50자로 어긋나지만 API(`UpdateMaterialBody`)를 따라 30자로 했다.

## 구조

```text
routes/_authenticated/home.tsx      `/home`. validateSearch로 ?sort= 검사
routes/-components/HomeRoute.tsx    search → HomePage(sort, onSortChange)
pages/app-header/AppHeader.tsx      로그인한 화면의 공통 헤더(내 자료 탭, 로그아웃)
pages/home/
├─ HomePage.tsx                     제목·정렬 메뉴·자료 넣기·빈 화면·오류·카드 그리드·무한 스크롤·이름 창·삭제 확인
└─ components/
   ├─ MaterialCard.tsx              순수 UI. 슬롯만 배치한다
   ├─ MaterialListSkeleton.tsx      첫 로딩의 자리 카드 6장(카드와 같은 자리·높이)
   ├─ MaterialCardItem.tsx          카드 내용(view) → 슬롯 요소(아이콘·버튼 모양·⋯ 메뉴)
   ├─ MaterialSortMenu.tsx          DropdownMenu type="radio" + "최근 학습 순 ⌄" 열기 버튼
   └─ RenameMaterialDialog.tsx      Dialog + Input
features/material/
├─ api/material-list.ts             useMaterialList: listMaterials를 useInfiniteQuery로 감쌈
├─ api/material-mutations.ts        useRenameMaterial, useRemoveMaterial: 성공하면 목록 무효화
├─ model/material-card.ts           MaterialSummary → 카드 상태·문구(toMaterialCardView), active 고르기
├─ model/material-sort.ts           정렬 선택지·기본값·URL 값 검사
└─ model/material-title.ts          자료 이름 검사
```

## 카드

`MaterialCard`는 API를 모른다. 부모가 `title`, `meta`, `progress`, `progressStartLabel`, `progressEndLabel`, `action`, `menu`, `active`를 슬롯으로 넘긴다. 그리드 안에서 높이를 맞추고 진행 막대·라벨·버튼을 아래에 붙인다. DropdownMenu가 portal 없이 뜨므로 `overflow-hidden`을 쓰지 않는다.

| 상태      | 조건                           | meta                    | 진행 막대     | 왼쪽 라벨                             | 오른쪽 라벨                 | 버튼                        | ⋯ 메뉴 |
| --------- | ------------------------------ | ----------------------- | ------------- | ------------------------------------- | --------------------------- | --------------------------- | ------ |
| 시작 전   | CONFIRMED, `buttonState` START | `N회차 · X자`           | 0             | 아직 시작 전                          | `N일 전에 넣음` (createdAt) | 시작하기                    | 있음   |
| 진행 중   | CONFIRMED, CONTINUE            | `N회차 · X자`           | 완료/전체     | `N회차 중 K회차 완료`                 | lastStudiedAt 상대 시각     | 이어서 하기                 | 있음   |
| 모두 완료 | CONFIRMED, RESTART             | `N회차 · X자`           | 가득          | `N회차 모두 완료`                     | lastStudiedAt 상대 시각     | 다시 하기 (text)            | 있음   |
| 처리 중   | SPLITTING·REFINING             | 스피너 + 회차 나누는 중 | 빈 트랙(장식) | 1분쯤 걸려요. 다른 화면으로 가도 돼요 | -                           | 스피너 + 나누는 중 (비활성) | 없음   |
| 실패      | FAILED                         | ! 나누지 못했어요       | 없음          | -                                     | -                           | 자세히 보기                 | 있음   |
| 확정 전   | DRAFT                          | -                       | 없음          | -                                     | -                           | 확정하기                    | 있음   |

- 버튼 모양: active 카드는 primary, 그 밖은 secondary, 다시 하기는 text.
- `charCount`가 0이면 meta는 `N회차`만.
- 글 뽑는 중이거나 글 뽑기에 실패한 자료는 목록 API가 주지 않는다(HOM-12).

### active 카드

주황 테두리와 primary 버튼을 주는 카드 하나다.

- 처음에는 가장 최근에 학습한(`lastStudiedAt`) 자료다. 정렬과 상관없다. 화면 정렬과 별개로 최근 학습 순 목록에서 찾고, 받은 페이지에 학습 기록이 없으면 60개까지 다음 페이지를 더 받는다(`useLastStudiedMaterialId`). 학습 기록이 있는 자료가 없으면 active 카드도 없다.
- 다른 카드를 누르면 그 카드가 active가 된다. 카드 클릭은 고르기만 하고 이동은 카드의 버튼으로 한다. 키보드로는 제목(버튼)으로 고른다. 카드 안의 버튼·⋯ 메뉴를 누른 것과 처리 중 카드는 고르지 않는다.
- 고른 값은 화면에만 있어 다시 들어오면 처음 기준으로 돌아간다. 고른 자료를 지워도 같다.

### 상대 시각

`shared/lib/relative-time.ts`. date-fns `intlFormatDistance(date, now, { locale: 'ko', numeric: 'auto' })`에 두 가지를 덧붙인다.

- 1분 미만·미래 시각은 "방금".
- 넣은 시각: "전"으로 끝나면 "에 넣음"("3일 전에 넣음"), 아니면 " 넣음"("어제 넣음").

기준 시각(`now`)은 화면을 처음 그릴 때 한 번 정한다.

## 로그아웃

- 헤더의 로그아웃 버튼(`AppHeader`, 자료 넣기·회차 구분 화면도 같다). `useLogout`으로 서버의 리프레시 토큰을 만료시키고, 성공 여부와 상관없이 이 기기의 토큰·캐시를 지운 뒤 `/login`으로 간다. 요청 중에 다시 눌러도 한 번만 보낸다.

## 정렬

- 최근 학습 순(기본)·최근 추가 순·이름 순. URL `?sort=`에 두고 기본값이면 뺀다. 바꿀 때 `replace`라 뒤로 가기 기록이 쌓이지 않는다.
- 모르는 값(`?sort=oops`)은 화면에서 기본 정렬로 본다. 주소창 값은 그대로 남는다.
- 정렬을 바꾸면 목록을 처음부터 다시 받고, 받는 동안 이전 목록을 보여 준다(`keepPreviousData`). 그동안은 다음 페이지를 받지 않는다.

## 목록

- 20개씩 받는다(`MATERIAL_PAGE_SIZE`). `page`는 1부터이고 응답의 `hasNext`로 다음 페이지를 판단한다. 목록 끝의 `InfiniteScrollTrigger`가 다음 페이지를 받는다. query key 규칙은 [client-api](client-api.md#무한-목록).
- 첫 로딩: `MaterialListSkeleton`.
- 첫 조회 실패: `StateView`(`FileIconCluster`, "자료를 불러오지 못했어요", "인터넷 연결을 확인하고 다시 시도해 주세요.", "다시 시도").
- 빈 목록: `StateView`(`illust-empty-file.svg`, "아직 넣은 자료가 없어요", "자료를 넣으면 회차로 나눠 필사할 수 있어요", [자료 넣기]).
- 제목 줄의 정렬 메뉴와 자료 넣기 버튼(`/upload`로 이동)은 빈 목록일 때만 숨긴다.
- 이미 받은 목록이 있으면 재조회(이름 변경·삭제 뒤)나 다음 페이지가 실패해도 목록을 그대로 둔다. 다음 페이지 실패는 목록 끝에 "더 불러오지 못했어요" + "다시 시도"를 둔다.

## 이름 바꾸기

- ⋯ → 이름 바꾸기 → `RenameMaterialDialog`. 지금 이름을 채우고 `maxLength` 30 + 글자 수를 보인다. Enter로도 저장한다.
- 앞뒤 공백을 뺀 값으로 검사하고 보낸다. 지금 이름과 같으면 저장 버튼 비활성.
- 저장 중에는 닫히지 않는다. 성공하면 목록을 다시 받은 뒤 닫는다. 실패하면 창을 열어 두고 서버 메시지(없으면 "이름을 바꾸지 못했어요")를 입력 칸 오류로 보인다.

## 삭제

- ⋯ → 삭제 → `dialog()` 확인 창(destructive).
- 확인하면 지우고 목록을 다시 받은 뒤 닫고 "자료를 삭제했어요" 토스트. 실패하면 창을 열어 두고 서버 메시지(없으면 "자료를 삭제하지 못했어요")를 경고 토스트로 보인다.

## 변경 이력

- 2026-12-11: 최초 작성 (#65). plan `2026-12-11-my-materials-plan.md`에서 옮김.
- 2026-12-13: 목록 API(#192)에 맞춤. 페이지는 1부터·`hasNext`, DRAFT 버튼은 "확정하기".
- 2026-12-13: active 카드를 최근 학습 자료 기준으로 하고 클릭으로 고를 수 있게 함.
- 2026-12-14: 로그인 가드 아래로 옮기고(#199), 헤더에서 로그아웃하게 함.
- 2026-12-14: 빈 화면·조회 실패·로딩 스켈레톤을 시안대로 만들고 [자료 넣기]를 둠.
- 2026-12-14: 확정한 자료의 카드 버튼을 회차 목록으로 연결.
- 2026-12-15: 실패·확정 전 카드 버튼을 회차 나누기로 연결.
- 2026-12-16: 경로를 `/`에서 `/home`으로 옮김. `/`는 시작 화면([onboarding-sample](onboarding-sample.md))이다.
