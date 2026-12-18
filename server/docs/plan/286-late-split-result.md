# Plan: 늦게 끝난 회차 나누기 결과의 덮어쓰기 수정

- 상태: 승인
- spec: `docs/spec/286-late-split-result.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `Material`에 요청한 지 5분을 넘었는지 답하는 메서드 | AC-4: 정확히 5분이면 넘지 않았다. AC-3: 5분에서 1초가 지나면 넘었다 |
| 2 | `DraftManager`의 `complete`와 `fail`이 5분을 넘긴 결과 버리기 | AC-1, AC-2, AC-3 (성공, 실패). AC-4: 5분 안의 결과는 저장한다 |
| 3 | 원문 저장 이벤트와 다시 나누기 이벤트에 요청한 시각 담기 | AC-1, AC-4: 붙여넣기, 글 뽑기 마치기, 다시 나누기의 이벤트가 그 일을 한 시각을 담는다 |
| 4 | 리스너가 요청한 시각을 넘기고, 서비스가 5분을 넘은 나누기를 시작하지 않기 | AC-5: AUTO와 NONE. 리스너는 이벤트의 시각을 그대로 넘긴다 |

## 구조
새 클래스, 새 DTO, 마이그레이션은 없다. 트랜잭션을 여는 곳은 바뀌지 않는다.

- `Material`
  - `static boolean isSplitExpired(LocalDateTime requestedAt, LocalDateTime now)`: `now`가 `requestedAt`의 5분 뒤보다 늦으면 참이다.
  - 5분의 상수는 `DraftManager`의 `STUCK_TIMEOUT`을 `Material`로 옮긴다. 정리의 조회도 이 상수를 쓴다.
  - `completeSplitting`, `failSplitting`은 바꾸지 않는다.
- 이벤트: `MaterialExtractedEvent(materialId, requestedAt)`, `ResplitStartedEvent(materialId, splitMethod, requestedAt)`. 시각은 이벤트를 내는 `MaterialManager`와 `DraftManager.startResplit`이 읽는다.
- 리스너: `sectionService.splitDraft(materialId, splitMethod, requestedAt)`을 부른다.
- `SectionService.splitDraft`의 순서
  1. `Material.isSplitExpired(requestedAt, 지금)`이면 로그를 남기고 끝낸다.
  2. 그 뒤는 지금과 같다. `draftManager.complete`와 `draftManager.fail`에 `requestedAt`을 함께 넘긴다.
- `DraftManager.complete`, `fail`: 자료를 잠가 읽은 **뒤에** 지금 시각을 읽는다. 5분을 넘었으면 로그를 남기고 아무것도 바꾸지 않는다. 지운 자료의 결과를 버리는 지금의 모양과 같다.
