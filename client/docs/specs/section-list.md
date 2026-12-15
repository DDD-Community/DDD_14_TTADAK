# 회차 목록

확정한 자료의 회차 목록 화면(`/materials/$materialId`, Figma 4.0, 위키 4.1). 회차마다 단계 칩과 시작하기·이어서 하기·다시하기 버튼을 보여 준다. 관련: [client-api](client-api.md), [client-ui-components](client-ui-components.md), 위키 LOG-905·907·1102·1103.

## HaYeong 확인 필요

정해지면 이 절에서 지우고 아래 본문을 고친다.

- **빈칸·백지로 가는 버튼:** 화면이 없어 `aria-disabled`로 둔다(눌러도 가지 않음). 1사이클에서는 따라쓰기만 마친 회차가 여기에 해당한다(아래 TRN-26).
- **따라쓰기만 마친 회차의 버튼(TRN-26, 결정 대기 Q1):** 규칙대로 "이어서 하기"(다음은 빈칸)로 보인다. 1사이클에는 빈칸이 없다.
- **돌아왔을 때의 설명:** Figma 두 화면이 모두 "아직 {자료}를 시작하지 않았어요…"라 돌아왔을 때는 설명을 그리지 않는다. 디자이너 문구 필요.
- **파일 칩:** API에 파일 형식·이름이 없어 그리지 않는다.
- **헤더 좁은 화면:** 390px에서 공용 헤더의 탭 글자가 세로로 깨진다(이 화면만의 문제가 아니다).

## 구조

```text
routes/_authenticated/materials.$materialId.index.tsx   숫자가 아닌 materialId는 404
routes/-components/SectionListRoute.tsx                 params → SectionListPage
pages/section-list/SectionListPage.tsx                  머리(SplitHeading)·합계(SplitSummary)·카드 목록·불러오는 중·오류
features/section-list/
├─ api/useSectionsQuery.ts        GET /materials/{materialId}/sections, 들어올 때마다 새로 물음(staleTime 0)
├─ components/SectionRow.tsx      회차 카드(순수 UI)
├─ components/SectionRowSkeleton.tsx
└─ lib/sectionAction.ts           버튼(getSectionAction)·강조·칩 모양(toSectionRows)
```

머리와 합계 줄은 회차 구분 화면과 같아 `@/features/section-split`의 `SplitHeading`·`SplitSummary`를 페이지에서 조립한다.

## 응답별 화면

| 상황                                   | 화면                                                                                                    |
| -------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| 불러오는 중                            | 제목 + 카드 자리 3장(카드와 같은 높이 170·라운드 28). 스크린리더에는 "회차 목록을 불러오는 중이에요"    |
| 첫 조회가 404 `DEFAULT_NOT_FOUND`      | 없는 화면(`NotFoundPage`)                                                                               |
| 첫 조회가 409 `MATERIAL_NOT_CONFIRMED` | 회차 나누기(`/materials/$materialId/split`)로 바꿔 간다(replace)                                        |
| 그 밖의 첫 조회 실패                   | "회차를 불러오지 못했어요" + [다시 시도]. 이미 받은 목록이 있으면 다시 묻다 실패해도 목록을 그대로 둔다 |

## 회차 버튼

위에서부터 처음 맞는 줄을 쓴다(LOG-907). API에 "가장 최근에 연 단계"와 "완료한 적 있음"이 없어 단계 상태만으로 정한다.

| 조건                  | 버튼        | 갈 단계             |
| --------------------- | ----------- | ------------------- |
| 세 단계 모두 시작 전  | 시작하기    | 따라쓰기            |
| 진행 중인 단계가 있음 | 이어서 하기 | 첫 진행 중 단계     |
| 백지 완료(LOG-905)    | 다시하기    | 따라쓰기(새 판)     |
| 그 밖                 | 이어서 하기 | 마치지 않은 첫 단계 |

버튼 글자는 Figma 카드 변형을 따른다(위키의 "다시 하기"보다 Figma 우선).

갈 단계가 따라쓰기면 `/materials/$materialId/sections/$sectionId/trace`로 간다. 따라 쓰기 끝의 "회차 목록으로"는 주소의 자료로 돌아온다(판 응답에 자료 id가 없어 주소에 둔다). 빈칸·백지는 화면이 없어 버튼이 `aria-disabled`다.

## 강조와 칩

| 화면 상태   | 조건                 | 강조하는 카드                            |
| ----------- | -------------------- | ---------------------------------------- |
| 처음 시작   | 모든 회차가 시작하기 | 첫 회차만. 그 따라쓰기 칩은 진행 중 모양 |
| 돌아왔을 때 | 그 밖                | 이어서 하기 회차 전부(없으면 없음)       |

- 강조 카드는 테두리 `border-brand`·주 버튼, 나머지는 `border-default`·보조 버튼.
- 칩: 시작 전 `idle`, 진행 중 `current`, 완료 `done`. 스크린리더에는 "따라쓰기 완료"처럼 상태를 함께 읽힌다.
- 회차가 없으면 처음 시작으로 보지 않는다(설명 없음).
- 처음 시작의 설명은 "아직 {자료}{을/를} 시작하지 않았어요. 1회차부터 시작해볼까요?"다.
- 좁은 화면에서는 칩 묶음과 시간·버튼이 줄을 바꾼다.

## 변경 이력

- 2026-12-14: 최초 작성. 회차 목록 화면과 API 연결(경로 연결은 다음 작업).
- 2026-12-14: 내 자료 카드 버튼에서 들어오도록 연결.
- 2026-12-14: 회차 확정 뒤 이 화면으로 오도록 연결.
- 2026-12-15: 버튼 → 따라 쓰기, 409 → 회차 나누기, 따라 쓰기 끝 "회차 목록으로" → 이 화면 연결. 내 자료의 실패·확정 전 카드 버튼은 회차 나누기로 간다.
- 2026-12-15: 따라 쓰기 경로를 `/materials/$materialId/sections/$sectionId/trace`로 바꿈(`?materialId=` 없앰).
