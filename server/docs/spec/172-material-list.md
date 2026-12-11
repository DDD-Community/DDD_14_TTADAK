# Spec: 내 자료 목록 조회 API 구현

- 상태: 승인
- 관련: `docs/domain/section.md`의 자료 카드, `docs/domain/material.md`, ADR-0007, `docs/api/openapi.yml`의 `listMaterials`, HOM-02 순서, HOM-03 자료 카드, HOM-06 처리 중인 자료, HOM-12 글 뽑기 중·실패 카드, LOG-907 버튼 이름, LOG-911 최근 학습 시각

## 목표
회원이 내 자료 화면에서 자기 자료를 카드로 본다. 정렬을 바꾸고 다음 페이지를 이어서 받는다.

## 범위
- 할 것:
  - 내 자료 목록 조회 API
  - 확정한 자료의 회차 수와 회차 글자 수의 합 구하기
  - 초안인 자료의 초안의 회차 수 구하기(초안 조회의 `sectionCount`와 같은 값. PR #180의 계약)
  - 요청 파라미터의 검증 실패와 타입 불일치를 `DEFAULT_VALIDATION_FAILED`와 그 필드로 응답하기(ADR-0007의 요구 17, 18. 2026-12-11 사용자 결정)
- 안 할 것:
  - 학습 기록으로 버튼 이름을 정하기. #175가 한다. 그 전에는 첫 문장을 열기만 하고 마친 문장이 없는 확정한 자료도 `START`다.
  - 완료한 회차 수의 계산. 1사이클에는 회차가 완료되지 않아 늘 0이다(HOM-03 자료 카드).
  - `RESTART`. 1사이클에는 오지 않는다.
  - 수가 넘칠 만큼 큰 `page`(예: 2,147,483,647). 서버는 500으로 응답한다.
  - 이름 순에서 대소문자, 한글과 영문의 차례. DB의 정렬 규칙을 따른다.
  - 다음 페이지를 받기 전에 자료가 늘거나 최근 학습 시각이 바뀌는 경우. 화면에 같은 자료가 두 번 오거나 빠진다.
  - 자료 한 페이지와 회차의 합을 따로 읽는 사이에 자료가 바뀌는 경우. 서버는 읽은 때의 값을 응답한다.
- 먼저 필요: #171(내 자료 계약). PR #180이 병합됐고 이 브랜치는 그 main 위에 있다.

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 회원이 정렬 없이, 또는 `RECENTLY_STUDIED`로 조회한다 | 최근 학습 시각이 늦은 자료가 먼저 온다. 최근 학습 시각이 없는 자료는 넣은 시각으로 견준다(HOM-02 순서) |
| AC-2 | 회원이 `RECENTLY_ADDED`로 조회한다 | 넣은 시각이 늦은 자료가 먼저 온다 |
| AC-3 | 회원이 `TITLE`로 조회한다 | 자료 이름의 오름차순이다 |
| AC-4 | 정렬의 값이 같은 자료가 둘 이상이다 | 나중에 넣은 자료가 먼저 온다 |
| AC-5 | 회원에게 처리 상태가 EXTRACTING인 자료, 글 뽑기에 실패한 FAILED 자료(실패 이유가 SPLIT_FAILED가 아님)가 있다 | 두 자료는 목록에 없다(HOM-12 글 뽑기 중·실패 카드) |
| AC-6 | 삭제된 자료, 다른 회원의 자료가 있다 | 두 자료는 목록에 없다 |
| AC-7 | 회원에게 CONFIRMED인 자료가 있다 | `sectionCount`는 회차 수, `charCount`는 회차 글자 수의 합, `completedSectionCount`는 0이다(HOM-03 자료 카드) |
| AC-8 | CONFIRMED인 자료에 최근 학습 시각이 있다 / 없다 | `buttonState`는 `CONTINUE` / `START`다(LOG-907 버튼 이름) |
| AC-9 | 회원에게 DRAFT인 자료가 있다. 다시 나누기가 실패한 DRAFT도 같다 | `sectionCount`는 초안의 회차 수, `charCount`는 원문의 글자 수, `buttonState`는 `CONFIRM`이다 |
| AC-10 | 회원에게 SPLITTING, REFINING인 자료가 있다 / 회차 나누기에 실패한 FAILED 자료가 있다 | `sectionCount`는 0, `charCount`는 원문의 글자 수, `buttonState`는 `PROCESSING` / `VIEW_DETAIL`이다(HOM-06 처리 중인 자료). 이전 초안이 남아 있어도 `sectionCount`는 0이다 |
| AC-11 | 목록에 올 자료가 `size`보다 많다 | 한 페이지에 `size`개가 오고 `hasNext`는 `true`다. 마지막 페이지의 `hasNext`는 `false`다 |
| AC-12 | 목록에 올 자료가 없다 | 200과 빈 `content`로 응답하고 `hasNext`는 `false`다 |
| AC-13 | 회원이 `page`에 1보다 작은 값을, `size`에 10보다 작거나 30보다 큰 값을 보낸다 / `sort`에 RECENTLY_STUDIED, RECENTLY_ADDED, TITLE이 아닌 값을 보낸다 | 400 `DEFAULT_VALIDATION_FAILED`이고 `error.data`에 그 필드가 있다 |

## API
`docs/api/openapi.yml`의 `GET /materials`(`listMaterials`)를 따른다.

- `page`는 1부터 센다. 보내지 않으면 1이다(2026-12-11 사용자 결정). 계약의 `page`를 1부터로 바꾼다.
- `size`는 10 이상 30 이하다. 보내지 않으면 20이다(2026-12-11 사용자 결정).
- `page`가 1보다 작거나 `size`가 10 미만이거나 30 초과이거나 `sort`가 상수가 아니면 400 `DEFAULT_VALIDATION_FAILED`와 그 필드다(AC-13). 계약에 400을 더한다.

## 데이터 변경
없음. `material`과 `section` 테이블을 읽기만 한다.
