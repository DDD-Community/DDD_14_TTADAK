# Plan: 확정 전 회차 초안 조회하기

- 상태: 승인
- spec: `docs/spec/85-draft-query.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 예상 시간 계산(`EstimatedMinutes`) | 도메인 단위 테스트. 1분 경계: 49자는 1분, 100자는 1분, 150자는 2분. 60분 경계: 5,949자는 59분, 5,950자는 60분, 6,000자는 60분, 6,449자는 60분, 6,500자는 70분. 600분 경계: 59,949자는 600분, 60,000자는 600분, 62,999자는 600분, 63,000자는 660분(AC-5) |
| 2 | 초안의 회차와 초안이 글자 수와 예상 시간을 답한다 | 도메인 단위 테스트. 회차 글자 수는 공백을 세고 줄바꿈을 세지 않는다(AC-4). 초안의 예상 시간은 회차 글자 수의 합으로 계산한다. 1,243·1,156·1,150·1,109·356·1,006자의 초안은 6,020자, 60분이다(AC-6) |
| 3 | 자료가 DRAFT인지 답하고, `MaterialReader`가 DRAFT인 자기 자료를 찾는다(`MATERIAL_DRAFT_NOT_READY` 오류 코드 포함). 자료 본문이 초안이 있는지 답한다 | 도메인 단위 테스트. DRAFT는 초안 상태다(AC-1). EXTRACTING·SPLITTING·FAILED·CONFIRMED는 초안 상태가 아니다(AC-2). 초안을 저장한 자료 본문은 초안이 있고, 저장하지 않은 자료 본문은 없다. 구현 계층 테스트(실제 DB). DRAFT인 자기 자료를 돌려준다(AC-1). FAILED인 자기 자료는 `MATERIAL_DRAFT_NOT_READY`로 거절한다(AC-2) |
| 4 | `MaterialContentFixture`가 초안을 받아 채운다 | (테스트 도우미라 테스트를 두지 않는다) |
| 5 | `DraftReader`가 자료 본문의 초안을 읽는다 | 구현 계층 테스트(실제 DB). 자료 본문의 초안을 순서대로 읽는다(AC-1) |
| 6 | `SectionService.findDraft` | 응용 계층 통합 테스트(실제 DB). DRAFT인 자기 자료는 자료 이름과 초안을 돌려준다. 다시 나누기가 실패한 DRAFT 자료도 앞의 초안을 돌려준다(AC-1). FAILED인 자기 자료는 `MATERIAL_DRAFT_NOT_READY`로 거절한다(AC-2, 확인 단계) |
| 7 | `SectionController`, `SectionControllerDocs`, 응답 DTO | 표현 계층 테스트. 200과 `materialTitle`, `sectionCount`, `charCount`, `estimatedMinutes`, 회차마다 `sectionOrder`(1부터), `title`, `keywords`, `charCount`, `estimatedMinutes`, `content`의 값(AC-1). 초안을 조회할 수 없는 자료면 409와 `MATERIAL_DRAFT_NOT_READY`, 메시지 "아직 회차 초안이 만들어지지 않았습니다."로 응답한다(AC-2) |
| 8 | `docs/domain/section.md`의 예상 시간 용어, `docs/api/openapi.yml`의 예상 시간 설명과 예시, `getDraft`의 409, `.claude/rules/api-design.md`의 규칙 | (문서라 테스트를 두지 않는다. 승인 ①에서 확인한다) |

- AC-3의 거절 조건마다의 확인은 `MaterialReaderTest`(#92)가 이미 한다. 서비스의 확인 단계는 DRAFT가 아닌 자료의 거절(`findDraftOfMember`) 하나만 확인한다(2026-12-10 담당자 결정).
- AC-2의 상태마다의 판단은 자료가 혼자 하므로 도메인 단위 테스트에만 둔다. 거절은 `MaterialReader`의 테스트가 대표 상태 하나로 확인한다. 409와 메시지의 응답은 표현 계층 테스트가 서비스를 대역으로 두고 확인한다.
- E2E 테스트는 두지 않는다(spec의 "안 할 것").

## 구조
- 표현: `SectionController.findDraft(memberId, materialId)` → `SectionService.findDraft` → `DraftResponse.from(materialDraft)`
- 응용: `SectionService.findDraft(memberId, materialId)`가 `MaterialDraft`를 돌려준다. 트랜잭션은 열지 않는다.
  1. `MaterialReader.findDraftOfMember(memberId, materialId)`로 DRAFT인 자기 자료를 찾는다. 없으면 `DEFAULT_NOT_FOUND`, DRAFT가 아니면 `MATERIAL_DRAFT_NOT_READY`(409)다.
  2. `DraftReader.find(materialId)`로 초안을 읽는다.
  3. `MaterialDraft.of(material, draft)`를 돌려준다.
- 구현: `DraftReader.find(materialId)`(회차 도메인)가 `MaterialContentRepository.findByMaterialIdAndStatus(materialId, ACTIVE)`로 자료 본문을 읽고, 자료 본문의 초안을 회차 도메인의 `Draft`로 바꿔 돌려준다. 자료 본문이 없거나 자료 본문이 초안이 없다고 답하면(`MaterialContent.hasDraft()`) 고칠 버그라서 `DEFAULT_INTERNAL_ERROR`를 던진다.
- 도메인:
  - `EstimatedMinutes.of(characterCount)`: 글자 수 ÷ 100을 LOG-1104대로 한 번 반올림한다. 반올림은 0.5를 올린다. 단위를 고르는 기준은 반올림하기 전의 값이다.
  - `DraftSection.characterCount()`, `DraftSection.estimatedMinutes()`: 글로 센다.
  - `Draft.characterCount()`: 회차 글자 수의 합. `Draft.estimatedMinutes()`: 그 합으로 `EstimatedMinutes`를 쓴다.
  - `Material.isDraft()`: 처리 상태가 DRAFT인지 답한다.
  - `MaterialContent.hasDraft()`: 초안을 저장했는지 답한다.
- 오류 코드: `ErrorCode.MATERIAL_DRAFT_NOT_READY`(409, "아직 회차 초안이 만들어지지 않았습니다.").
- 응용 DTO: `MaterialDraft(materialTitle, draft)` (`section/application/dto/`)
- 응답 DTO: `DraftResponse(materialTitle, sectionCount, charCount, estimatedMinutes, sections)`, 중첩 `DraftSectionResponse(sectionOrder, title, keywords, charCount, estimatedMinutes, content)`. 순서는 초안 목록의 차례에 1을 더한 값이다.
