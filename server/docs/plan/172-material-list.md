# Plan: 내 자료 목록 조회 API 구현

- 상태: 승인
- spec: `docs/spec/172-material-list.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `MaterialFixture`가 최근 학습 시각을 받아 채운다. 회차 Fixture가 글자 수를 받는지 확인한다 | (테스트 도우미라 테스트를 두지 않는다) |
| 2 | 자료 카드(`MaterialCard`)가 회차 수, 총 분량, 완료한 회차 수, 버튼 이름을 답한다 | 도메인 단위 테스트. CONFIRMED는 받은 회차 수와 합, 완료 0(AC-7). CONFIRMED의 최근 학습 시각이 있으면 `CONTINUE`, 없으면 `START`(AC-8). DRAFT·SPLIT_FAILED인 DRAFT는 받은 회차 수, 원문 글자 수, `CONFIRM`(AC-9). SPLITTING·REFINING은 `PROCESSING`, 나누기 실패 FAILED는 `VIEW_DETAIL`(AC-10) |
| 3 | `MaterialReader`가 회원의 자료 한 페이지를 정렬해 찾는다 | 구현 계층 테스트(실제 DB). 정렬 세 가지(AC-1~AC-3), 최근 학습 시각이 없는 자료는 넣은 시각으로 견줌(AC-1), 같은 값이면 나중에 넣은 자료가 먼저(AC-4). EXTRACTING·글 뽑기 실패 FAILED가 없음(AC-5). 삭제된 자료와 다른 회원의 자료가 없음(AC-6). 다음 페이지 여부(AC-11). 자료가 없으면 빈 목록(AC-12) |
| 4 | `SectionReader`가 자료들의 자료 카드를 만든다 | 구현 계층 테스트(실제 DB). 자료마다 회차 수와 회차 글자 수의 합을 구한다. 다른 자료의 회차를 섞지 않는다(AC-7). DRAFT인 자료는 초안의 회차 수를 구하고 다른 자료의 초안을 섞지 않는다(AC-9). 초안이 남은 SPLITTING 자료는 0이다(AC-10) |
| 5 | `MaterialService.findMaterials`와 응용 계층 DTO | 응용 계층 통합 테스트 하나. 자료 한 페이지의 순서와 다음 페이지 여부를 유지한 채 자료 카드가 된다(AC-7, AC-11) |
| 6 | 전역 예외 처리기가 요청 파라미터의 검증 실패와 타입 불일치를 `DEFAULT_VALIDATION_FAILED`와 그 필드로 응답한다 | 표현 계층 테스트(`ErrorResponseTest`). 검증을 통과하지 못한 파라미터, 타입으로 바꾸지 못한 파라미터가 `error.data`에 있다(AC-13). 경로 변수의 타입 불일치와 필수 파라미터의 누락은 그대로 `DEFAULT_MALFORMED_REQUEST`다 |
| 7 | `MaterialController`, `MaterialControllerDocs`, 응답 DTO | 표현 계층 테스트. 200과 카드의 필드 값. `null`인 `lastStudiedAt`도 응답에 있다. `buttonState`는 늘 값이 있다. `sort`를 보내지 않으면 `RECENTLY_STUDIED`, `page` 1, `size` 20으로 넘긴다. `page`에 0을 보내면 400 `DEFAULT_VALIDATION_FAILED`와 `page`다(AC-13, API마다 하나) |
| 8 | 계약의 `GET /materials`에 400을 더하고 `page`를 1부터로 바꾼다 | (문서라 테스트를 두지 않는다) |

- E2E 테스트는 두지 않는다. 자료 여정의 E2E는 #158이 만든다.

## 구조
- 표현: `MaterialController.findMaterials(memberId, sort, page, size)` → `FindMaterialPage.of(sort, OffsetLimit.of(page, size))` → `MaterialService.findMaterials` → `MaterialSummaryResponse.from`을 `PageResponse.of(content, hasNext)`로 묶음
  - 세 값은 `@RequestParam`으로 받는다. 기본값은 `RECENTLY_STUDIED`, 1, 20. `page`는 1 이상이고 `size`는 10 이상 30 이하다(2026-12-11 사용자 결정). `@Min`과 `@Max`는 컨트롤러와 `MaterialControllerDocs`에 같게 둔다. `page`와 `size`는 공용 `OffsetLimit`(`shared/page`)으로 묶어 넘긴다.
  - 정렬 enum `MaterialSort(RECENTLY_STUDIED, RECENTLY_ADDED, TITLE)`은 자료의 구현 계층에 둔다. 조회 조건이고 도메인의 개념이 아니다.
- 응용: `MaterialService.findMaterials(memberId, FindMaterialPage)`. 자료 목록의 주인이 자료라서 자료 도메인에 두고, 회차 도메인의 `SectionReader`를 부른다. 자료 도메인은 회차 도메인의 `SectionReader` 말고는 참조하지 않는다(ADR-0013)
  1. `MaterialReader.findAll(memberId, sort, offsetLimit)` → `MaterialSlice(materials, hasNext)`
  2. `SectionReader.findCards(materials)` → `List<MaterialCard>`
  3. `MaterialCards.of(cards, hasNext)`를 돌려준다
  - 트랜잭션은 열지 않는다. 읽기만 한다.
- 구현
  - `MaterialReader.findAll`: 회원의 삭제되지 않은 자료 중 처리 상태가 `ProcessingStatus.LISTED`이거나 실패 이유가 SPLIT_FAILED인 자료를 정렬해 한 페이지 읽는다. 정렬은 `MaterialSort`가 답한다. RECENTLY_STUDIED는 `COALESCE(lastStudiedAt, createdAt)` 내림차순, RECENTLY_ADDED는 id 내림차순, TITLE은 이름 오름차순이고, 마지막 기준은 id 내림차순이다. `MaterialSlice`는 자료의 구현 계층 record다.
  - `SectionReader.findCards`: 자료들의 id로 회차 수와 회차 글자 수의 합을 한 번의 묶음 조회로 구하고, DRAFT인 자료는 자료 본문의 초안에서 회차 수를 따로 한 번의 묶음 조회로 구해, 자료마다 `MaterialCard`를 만든다. 확정하지 않았고 초안도 아닌 자료는 0이다. #154가 같은 이름의 클래스를 만들어, 늦게 병합하는 쪽이 둘을 합친다.
  - 인프라: `MaterialQueryDslRepository.findAll`(QueryDSL. `MaterialRepository`가 상속한다), `SectionRepository`에 자료별 합계의 묶음 조회, `MaterialContentRepository`에 자료별 초안의 묶음 조회(초안 칼럼만 읽는 projection)
- 공통: 전역 예외 처리기는 요청 본문, multipart 폼과 같이 `@RequestParam`의 검증 실패와 타입 불일치도 필드로 응답한다.
- 도메인: `MaterialCard`(자료 도메인의 record)가 자료와 회차 합계로 `sectionCount`, `charCount`, `completedSectionCount`, 버튼 이름을 스스로 답한다. 버튼 이름은 자료의 처리 상태로 답하고(null이 없다), 응답 DTO는 값만 옮긴다. 자료는 최근 학습 시각이 있는지(`isStudied`)와 확정했는지(`isConfirmed`)를 답한다.
- DTO
  - 입력: `FindMaterialPage(sort, offsetLimit)`
  - 응용 결과: `MaterialCards(cards, hasNext)`
  - 응답: 공용 `PageResponse<T>(content, hasNext)`(`shared/response`)와 `MaterialSummaryResponse`
