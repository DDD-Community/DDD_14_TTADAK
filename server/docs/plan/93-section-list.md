# Plan: 확정한 회차 목록 조회하기

- 상태: 승인
- spec: `docs/spec/93-section-list.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 회차가 예상 시간을 답하고, 회차 목록(`Sections`)이 글자 수의 합과 예상 시간을 답한다 | 도메인 단위 테스트. 1,243자 회차는 12분이다(AC-5). 1,243·1,156·1,150·1,109·356·1,006자 회차의 목록은 6,020자, 60분이다(AC-6) |
| 2 | 자료가 CONFIRMED인지 답하고, `MaterialReader`가 CONFIRMED인 자기 자료를 찾는다(`MATERIAL_NOT_CONFIRMED` 오류 코드 포함) | 도메인 단위 테스트. CONFIRMED는 확정 상태다(AC-1). EXTRACTING·SPLITTING·REFINING·DRAFT·FAILED는 확정 상태가 아니다(AC-2). 구현 계층 테스트(실제 DB). CONFIRMED인 자기 자료를 돌려준다(AC-1). DRAFT인 자기 자료는 `MATERIAL_NOT_CONFIRMED`로 거절한다(AC-2) |
| 3 | `SectionReader`가 자료의 회차를 순서대로 읽는다 | 구현 계층 테스트(실제 DB). 순서와 다르게 저장한 회차도 순서대로 읽는다. 다른 자료의 회차와 삭제된 회차는 읽지 않는다(AC-1) |
| 4 | `SectionService.findSections` | 응용 계층 통합 테스트(실제 DB). 확정한 자기 자료는 자료 이름과 회차 목록을 돌려준다(AC-1). DRAFT인 자기 자료는 `MATERIAL_NOT_CONFIRMED`로 거절한다(AC-2, 확인 단계) |
| 5 | `SectionController`, `SectionControllerDocs`, 응답 DTO | 표현 계층 테스트. 200과 `materialTitle`, `sectionCount`, `charCount`, `estimatedMinutes`, 회차마다 `sectionId`, `sectionOrder`, `title`, `keywords`, `charCount`, `estimatedMinutes`, `steps`의 값. `content`는 없다(AC-1). 회차마다 `steps`는 `TYPING`, `BLANKS`, `RECALL`의 순서이고 상태는 모두 `NOT_STARTED`다(AC-4). 확정하지 않은 자료면 409와 `MATERIAL_NOT_CONFIRMED`, 메시지 "아직 회차를 확정하지 않은 자료입니다."로 응답한다(AC-2) |
| 6 | `docs/api/openapi.yml`의 `getSections`: 409 응답을 더하고, CONFIRMED가 아닌 자료의 "빈 배열과 0" 설명을 지우고, `steps`가 지금은 모두 `NOT_STARTED`라고 적는다 | (문서라 테스트를 두지 않는다. 승인 ①에서 확인한다) |

- AC-3의 거절 조건마다의 확인은 `MaterialReaderTest`(#92)가 `find`로 이미 한다. 서비스의 확인 단계는 CONFIRMED가 아닌 자료의 거절 하나만 확인한다.
- AC-2의 상태마다의 판단은 자료가 혼자 하므로 도메인 단위 테스트에만 둔다. 거절은 `MaterialReader`의 테스트가 대표 상태 하나로 확인한다. 409와 메시지의 응답은 표현 계층 테스트가 서비스를 대역으로 두고 확인한다.
- E2E 테스트는 두지 않는다(spec의 "안 할 것").

## 구조
- 표현: `SectionController.findSections(memberId, materialId)` → `SectionService.findSections` → `SectionListResponse.from(materialSections)`
- 응용: `SectionService.findSections(memberId, materialId)`가 `MaterialSections`를 돌려준다. 트랜잭션은 열지 않는다.
  1. `MaterialReader.findConfirmed(memberId, materialId)`로 CONFIRMED인 자기 자료를 찾는다. 없으면 `DEFAULT_NOT_FOUND`, CONFIRMED가 아니면 `MATERIAL_NOT_CONFIRMED`(409)다.
  2. `SectionReader.findAll(materialId)`로 자료의 회차를 순서대로 읽는다.
  3. `MaterialSections.of(material, sections)`를 돌려준다.
- 구현: `SectionReader.findAll(materialId)`(회차 도메인)가 `SectionRepository.findAllByMaterialIdAndStatusOrderBySectionOrder(materialId, ACTIVE)`로 회차를 읽고 `Sections`로 돌려준다.
- 도메인:
  - `Section.estimatedMinutes()`: 글자 수로 `EstimatedMinutes`를 쓴다.
  - `Sections(List<Section>)`: 회차 목록. `characterCount()`는 회차 글자 수의 합, `estimatedMinutes()`는 그 합으로 `EstimatedMinutes`를 쓴다. 초안의 `Draft`와 같은 모양이다.
  - `Material.isConfirmed()`: 처리 상태가 CONFIRMED인지 답한다.
- 오류 코드: `ErrorCode.MATERIAL_NOT_CONFIRMED`(409, "아직 회차를 확정하지 않은 자료입니다.").
- 응용 DTO: `MaterialSections(materialTitle, sections)` (`section/application/dto/`). `sections`는 `Sections`다.
- 응답 DTO: `SectionListResponse(materialTitle, sectionCount, charCount, estimatedMinutes, sections)`, 중첩 `SectionSummaryResponse(sectionId, sectionOrder, title, keywords, charCount, estimatedMinutes, steps)`, 중첩 `SectionStepResponse(activity, status)`. 계약의 `ActivityType`과 `StepStatus`는 응답 DTO 안의 enum이다. 단계 목록은 응답 DTO가 `TYPING`, `BLANKS`, `RECALL`의 순서로 `NOT_STARTED`를 채운다.
