# Plan: 내 자료 목록의 버튼 상태 연동

- 상태: 승인
- spec: `docs/spec/175-material-button-state.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `StudyRecordFixture`가 회차, 회원, 완료 시각을 받아 학습 기록을 채운다 | (테스트 도우미라 테스트를 두지 않는다) |
| 2 | 자료 카드(`MaterialCard`)가 학습을 시작했는지(`studyStarted`)를 갖고, 확정한 자료의 버튼 이름을 그 값으로 답한다. 자료의 `isStudied`는 쓰는 곳이 없어져 지운다 | 도메인 단위 테스트. 확정한 자료는 학습을 시작했으면 `CONTINUE`, 시작하지 않았으면 `START`다. 최근 학습 시각이 없어도 학습을 시작했으면 `CONTINUE`다(AC-1, AC-2). 확정하지 않은 자료의 버튼 이름은 그대로다(#172 테스트) |
| 3 | `StudyReader`가 자료들 중 학습 기록이 있는 자료의 id를 찾는다 | 구현 계층 테스트(실제 DB). 진행 중인 판과 완료한 판이 있는 자료를 찾는다(AC-1). 학습 기록이 없는 자료는 없다(AC-2). 자료가 여럿이면 학습 기록이 있는 자료만 찾고 다른 자료의 학습 기록을 섞지 않는다(AC-3). 받은 자료가 없으면 빈 집합이다 |
| 4 | `SectionReader.findCards`가 학습 기록이 있는 자료의 id를 받아 자료 카드의 `studyStarted`를 채운다 | 구현 계층 테스트(실제 DB). 받은 id에 든 자료의 카드만 학습을 시작한 것이다(AC-3). 기존 테스트는 빈 집합을 넘기도록 고친다 |
| 5 | 목록 조회 `findMaterials`를 `MaterialService`에서 새 `MaterialCardService`로 옮긴다. 동작은 그대로다 | 기존 목록 테스트를 `MaterialCardServiceTest`로 옮긴다(172:AC-7, 172:AC-11). 새 테스트를 더하지 않는다 |
| 6 | `MaterialCardService.findMaterials`가 `StudyReader`를 불러 자료 카드에 학습을 시작했는지를 넘긴다 | 응용 계층 통합 테스트. 학습 기록이 있는 확정한 자료는 `CONTINUE`, 없는 자료는 `START`로 자료 한 페이지의 순서를 지킨 채 돌아온다(AC-1~AC-3). 옮긴 목록 테스트를 고친다 |
| 7 | `MaterialController`가 `MaterialCardService`를 주입받아 `findMaterials`를 부른다. `MaterialControllerTest`와 `MaterialCard`를 만드는 테스트의 생성자를 새 모양에 맞춘다 | (컴파일만 맞춘다. 새 테스트를 두지 않는다) |
| 8 | `docs/domain/section.md`의 자료 카드와 `docs/domain/study.md`를 고친다 | (문서라 테스트를 두지 않는다) |

- E2E 테스트는 두지 않는다. 자료 여정의 E2E는 #158이 만든다.
- 표현 계층 테스트는 새로 두지 않는다. 응답 DTO와 `buttonState`의 응답 모양은 #172가 확인한다.

## 구조
- 표현: `MaterialController`가 `MaterialService`와 `MaterialCardService`를 주입받는다. `findMaterials`만 `MaterialCardService`를 부른다. `MaterialSummaryResponse`는 `MaterialCard.buttonState()`를 그대로 옮긴다.
- 응용: 서비스를 둘로 나눈다. 올리기와 고치기의 의존(`fileValidator`, `materialManager`, `materialExtractor`)과 목록 조회의 의존(`sectionReader`, `studyReader`)이 겹치지 않기 때문이다. 서비스를 도메인마다 하나 쓰기를 권장하는 `.claude/rules/conventions.md`의 "서비스와 구현 계층"을 따르지 않는 이유다. 서비스의 의존 수는 정하지 않았다(같은 파일의 "팀 협의 필요").
  - `MaterialService`: `upload`, `paste`, `rename`, `findStatus`. 의존은 `fileValidator`, `materialManager`, `materialExtractor`, `materialReader`다.
  - `MaterialCardService`(새 클래스): `findMaterials(memberId, FindMaterialPage)`. 의존은 `materialReader`, `sectionReader`, `studyReader`다. 이름은 `docs/domain/material.md`의 용어 자료 카드에서 땄다.
  - 둘은 서로를 부르지 않는다.
  - `MaterialCardService.findMaterials`의 호출 순서는 아래와 같다.
  1. `MaterialReader.findAll(memberId, sort, offsetLimit)` → `MaterialSlice(materials, hasNext)`
  2. `StudyReader.findStartedMaterialIds(materialSlice.materialIds())` → `Set<Long>`
  3. `SectionReader.findCards(materials, startedMaterialIds)` → `List<MaterialCard>`
  4. `MaterialCards.of(cards, hasNext)`를 돌려준다
  - 트랜잭션은 열지 않는다. 읽기만 한다.
  - 자료의 응용 계층이 학습 도메인의 구현 계층을 부른다(ADR-0013).
- 구현
  - `StudyReader.findStartedMaterialIds(materialIds)`: 학습 도메인의 구현 계층(`study/implement`)이고 새 클래스다. 자료들의 id로 학습 기록이 있는 자료의 id를 한 번의 조회로 읽는다. 학습 기록은 회차를 가리키므로 회차와 이어 자료의 id를 구한다. #166도 같은 클래스에 읽는 메서드를 더한다.
  - `SectionReader.findCards`: 받은 id 집합에 든 자료의 카드를 학습을 시작한 것으로 만든다. 그 밖의 읽기(회차 합계, 초안의 회차 수)는 바뀌지 않는다.
  - `MaterialSlice.materialIds()`: 자료 한 페이지의 자료 id를 답한다.
- 인프라: `StudyRecordRepository`에 자료 id들로 학습 기록이 있는 자료의 id를 묶어 읽는 조회를 더한다. 삭제되지 않은 학습 기록과 회차만 읽는 조건을 메서드 이름에 적는다. 학습 기록과 회차를 id로 잇는 JPQL이고, 두 엔티티 사이에 연관관계를 두지 않는다.
- 도메인: `MaterialCard(material, sectionCount, sectionCharacterCount, studyStarted)`. 확정한 자료의 `buttonState()`는 `studyStarted`가 참이면 `CONTINUE`, 거짓이면 `START`다. `studyStarted`는 학습 도메인이 알려 준 값이다. 회차 도메인의 도메인 계층은 학습 도메인을 참조하지 않는다.
- DTO: 새 DTO는 없다.
