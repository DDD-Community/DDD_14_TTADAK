# Plan: 회차 목록의 따라 쓰기 단계 상태

- 상태: 승인
- spec: `docs/spec/166-section-step-status.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 회차 도메인의 `Activity`, `StepStatus`, `SectionStep`, `TypingSectionIds`. 표현 계층 `SectionListResponse` 안의 두 enum을 도메인으로 옮긴다 | 도메인 단위 테스트(매핑). 진행 중 목록의 회차는 `TYPING`이 `IN_PROGRESS`(AC-2), 완료 목록의 회차는 `COMPLETED`(AC-3), 두 목록에 없는 회차는 세 단계 모두 `NOT_STARTED`(AC-1). 어느 경우든 `BLANKS`, `RECALL`은 `NOT_STARTED`이고 순서는 `TYPING`, `BLANKS`, `RECALL`이다(AC-5). 두 목록에 같은 회차가 있으면 `DEFAULT_INTERNAL_ERROR`로 거절한다 |
| 2 | 학습 도메인의 `TypingRecords`(따라 쓰기 판의 일급 컬렉션)와 `StudyRecord.isCompleted()` | 도메인 단위 테스트(경계 케이스). 진행 중인 판만 있는 회차는 진행 중(AC-2). 완료한 판만 있는 회차는 완료(AC-3). 완료한 판과 진행 중인 판이 함께 있는 회차(완료 뒤 다시 시작)는 진행 중이고 완료 목록에 없다(AC-4). 판이 없는 회차는 어느 목록에도 없다(AC-1). 회차 여럿의 판이 섞여도 회차마다 따로 정한다(AC-6) |
| 3 | `StudyReader.findTypingSectionIds(sectionIds)`와 `StudyRecordRepository`의 조회 | 구현 계층 테스트(실제 DB). 받은 회차의 따라 쓰기 판으로 목록을 만든다(AC-2, AC-3, AC-4). 받지 않은 회차의 판과 삭제 상태인 판은 읽지 않는다(AC-6) |
| 4 | `SectionService.findSections`가 `StudyReader`를 불러 `MaterialSections`에 담는다 | 응용 계층 통합 테스트(실제 DB). 한 자료에 연 적 없는 회차, 진행 중인 회차, 완료한 회차가 있으면 회차마다 자기의 `TYPING` 상태를 받는다(AC-6) |
| 5 | `SectionListResponse`가 회차마다의 단계로 `steps`를 만든다. `SectionControllerDocs`의 설명, `docs/api/openapi.yml`의 `getSections` 설명과 예시(`BLANKS`가 `IN_PROGRESS`인 예를 `NOT_STARTED`로)를 고친다 | 표현 계층 테스트. 응용 계층이 준 단계 상태가 `steps`에 순서대로 담긴다(AC-2의 대표) |
| 6 | E2E `StudyJourneyScenarioTest` | 자료 확정, 따라 쓰기 열기, 회차 목록 조회, 칸 수 남기기, 모든 문장 쓰기, 회차 목록 조회의 여정. 처음 조회의 `TYPING`은 `IN_PROGRESS`, 다음 조회는 `COMPLETED`다(AC-7) |

- 진행 중과 완료를 가르는 경계 케이스는 2가 맡는다. 1은 매핑과 겹침 거절만, 3은 조회의 조건만 확인한다.

## 구조
- 표현: `SectionController.findSections` → `SectionService.findSections(memberId, materialId)` → `SectionListResponse.from(MaterialSections)`. 흐름은 그대로다. `SectionSummaryResponse.of(SectionSummary, List<SectionStep>)`가 단계를 받아 `SectionStepResponse`로 바꾼다. 응답의 필드와 JSON 모양은 바뀌지 않는다.
- 응용(회차): `SectionService.findSections(memberId, materialId)`. 트랜잭션을 열지 않는다(지금과 같다).
  1. `MaterialReader.findConfirmed(memberId, materialId)`로 확정한 자기 자료를 찾는다.
  2. `SectionReader.findAll(materialId)`로 회차를 읽는다.
  3. `StudyReader.findTypingSectionIds(sections.sectionIds())`로 `TypingSectionIds`를 받는다(ADR-0013, 위 도메인의 응용 계층이 아래 도메인의 `Reader`를 부른다).
  4. `MaterialSections.of(material, sections, typingSectionIds)`로 돌려준다.
- 구현(학습): `StudyReader.findTypingSectionIds(Collection<Long> sectionIds)`. 받은 회차의 삭제되지 않은 따라 쓰기 판을 한 번에 읽어 `TypingRecords`를 만들고, `TypingRecords.toTypingSectionIds()`의 결과를 돌려준다. 회원 id로 거르지 않는다. 회차 id는 1에서 확인한 자기 자료의 것이고, 다른 회원은 남의 회차의 판을 열 수 없다(`findStartedMaterialIds`와 같다).
- 도메인(학습): `TypingRecords(List<StudyRecord>)`. 회차마다 진행 중인 판이 있으면 진행 중, 없고 완료한 판이 있으면 완료로 나눠 회차 도메인의 `TypingSectionIds`를 만든다. `StudyRecord.isCompleted()`는 완료 시각이 있는지 답한다.
- 도메인(회차): `TypingSectionIds(Set<Long> inProgressSectionIds, Set<Long> completedSectionIds)`. compact 생성자가 두 목록이 겹치면 `CustomException(DEFAULT_INTERNAL_ERROR, 겹친 회차 id를 담은 메시지)`를 던진다. `stepsOf(Long sectionId)`가 `TYPING`, `BLANKS`, `RECALL` 순서의 `SectionStep` 목록을 준다. `SectionStep(Activity activity, StepStatus status)`. `Sections`에 회차 id 목록을 주는 `sectionIds()`를 더한다.
- 응용 DTO(회차): `MaterialSections(materialTitle, sections, typingSectionIds)`.
