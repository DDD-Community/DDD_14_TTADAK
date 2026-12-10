# Plan: 조정한 초안을 확정해 회차 만들기

- 상태: 승인
- spec: `docs/spec/86-confirm-sections.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 자료: `Material.confirm()`(DRAFT이면 CONFIRMED, 실패 이유 없앰. 아니면 `MATERIAL_NOT_DRAFT`), 오류 코드 `MATERIAL_NOT_DRAFT`(409, "확정할 수 없는 자료입니다.") | 도메인 단위 테스트: AC-1 (실패 이유 없는 DRAFT와 `SPLIT_FAILED`인 DRAFT가 CONFIRMED가 되고 실패 이유가 없다). AC-11 (EXTRACTING, SPLITTING, REFINING, FAILED, CONFIRMED가 저마다 `MATERIAL_NOT_DRAFT`로 거절되고 처리 상태와 실패 이유가 그대로다) |
| 2 | 회차: `DraftSection.fromMember(title, keywords, content)`(제목과 키워드의 앞뒤 공백을 지운다. 글은 그대로) | 도메인 단위 테스트: AC-2 (앞뒤 공백이 있는 제목과 키워드가 공백 없는 값이 되고, 앞뒤 공백이 있는 글은 그대로다) |
| 3 | 회차: `Section.confirm(materialId, sectionOrder, draftSection)`이 회차 하나의 규칙을 검사하고 글자 수를 센다. field의 자리는 순서 - 1이다 | 도메인 단위 테스트: AC-4 (제목 공백뿐, 31자, 줄바꿈은 `sections[i].title`로 거절. 1자와 30자는 통과). AC-5 (키워드 0개와 4개, 공백뿐인 키워드와 13자, 같은 키워드 둘, 글에 없는 키워드는 `sections[i].keywords`로 거절. 1개와 3개, 1자와 12자는 통과). AC-6 (공백뿐인 글은 `sections[i].content`로 거절). field의 자리는 대표로 순서 2의 회차가 `sections[1]`인 것 하나 |
| 4 | 회차: `Draft.confirm(materialId)`가 목록의 규칙을 검사하고 회차를 순서 1부터 만든다 | 도메인 단위 테스트: AC-1 (회차 셋이 보낸 순서대로 순서 1, 2, 3이고 제목, 키워드, 글, 글자 수가 받은 값이다). AC-3 (빈 목록은 `sections`로 거절). AC-7 (회차 둘 중 하나가 599자, 1,801자이면 `sections[i].content`로 거절. 600자와 1,800자는 통과. 줄바꿈은 세지 않는다). AC-8 (회차 하나는 599자와 1,801자도 통과). AC-9 (합이 100,001자이면 `sections`로 거절, 100,000자는 통과) |
| 5 | `MaterialRepository`의 잠그는 조회, `DraftManager.confirm(memberId, materialId)`. `DraftManager.startResplit`도 잠그는 조회로 바꾼다 | 구현 계층 테스트: AC-1 (DB의 자료가 CONFIRMED이고 실패 이유가 없고 `ai_split`이 그대로다). AC-12 (다른 회원의 자료는 `DEFAULT_NOT_FOUND`. 없는 자료와 지워진 자료는 같은 조회 조건이라 대표 하나). 거절(AC-11)의 전수는 작업 1이 맡는다. #84의 `startResplit` 테스트가 계속 통과한다 |
| 6 | `SectionsConfirmedEvent(materialId)`, `AdjustedSection`, `SectionManager.confirm(materialId, adjustedSections)`: 조정한 회차로 초안을 만들어 확정하고, 회차를 저장하고 확정 이벤트를 낸다 | 구현 계층 테스트: AC-1 (DB의 회차가 보낸 순서대로이고 `content`가 항목 하나다). AC-2 (앞뒤 공백이 있는 제목과 키워드는 지운 값으로, 글은 받은 그대로 저장된다). AC-13 (낸 이벤트에 자료의 id가 담긴다) |
| 7 | `SectionService.confirm(memberId, confirmDraft)`, `ConfirmDraft`, `ConfirmedMaterial` | 응용 계층 통합 테스트: AC-1 (자료가 CONFIRMED이고 회차가 저장되고, 돌려준 값에 자료와 회차가 있다). AC-10 (규칙을 어긴 목록이면 회차가 없고 자료가 DRAFT 그대로다. 대표로 AC-7의 599자 하나. 다른 규칙도 같은 롤백을 지난다). AC-13 (확정 이벤트를 받는 fake가 실패하면 회차가 없고 자료가 DRAFT 그대로다). AC-14 (확정 5개를 동시에 시작하면 성공 1, `MATERIAL_NOT_DRAFT` 4, 회차는 한 벌). AC-15 (fake AI가 정제 요청의 응답을 붙잡은 채 확정과 NONE 다시 나누기를 동시에 시작한다. 성공은 하나다. 확정이 성공했으면 자료 CONFIRMED와 회차 한 벌이고 다시 나누기는 `MATERIAL_NOT_SPLITTABLE`이다. 다시 나누기가 성공했으면 자료 REFINING, 회차 없음이고 확정은 `MATERIAL_NOT_DRAFT`다) |
| 8 | `SectionController.confirm`, `SectionControllerDocs`, `SectionConfirmRequest`, `SectionConfirmResponse` | 표현 계층 테스트: AC-1 (200과 `materialId`, `status` CONFIRMED, `sectionCount`. 서비스가 받은 회원, 자료의 id, 회차의 제목, 키워드, 글이 요청의 값이다). 거절은 작업 1, 3, 4, 5가 맡는다 |
| 9 | API 계약: spec의 `API`대로 `docs/api/openapi.yml`의 설명을 고친다. 구현과 계약이 같은지 확인한다 | `/v3/api-docs`의 경로, 요청, 응답이 `docs/api/openapi.yml`과 같다 (사람이 확인) |

- 400 중 값이 없는 요청(`sections`, `title`, `keywords`, `content`가 없음)은 Validation이 하므로 테스트하지 않는다.
- 401은 인증 필터가 하므로 이 API의 테스트를 두지 않는다.
- 확정 이벤트를 받는 쪽은 후속 티켓이 만든다. 이 티켓의 테스트는 이벤트를 기록하고 시키면 실패하는 fake 리스너를 통합 테스트의 설정에 더해 쓴다.

## 구조
```
POST /api/materials/{materialId}/confirmation
SectionController.confirm(memberId, materialId, SectionConfirmRequest)
  → ConfirmDraft confirmDraft = request.toConfirmDraft(materialId)
  → ConfirmedMaterial confirmedMaterial = sectionService.confirm(memberId, confirmDraft)
  → 200 SectionConfirmResponse.from(confirmedMaterial)

SectionService.confirm(Long memberId, ConfirmDraft confirmDraft)          쓰기 트랜잭션 (@Transactional)
  1. Material material = draftManager.confirm(memberId, materialId)
       자료를 잠가 읽는다 (없으면 DEFAULT_NOT_FOUND)
       material.confirm()                       (DRAFT가 아니면 MATERIAL_NOT_DRAFT)
  2. List<AdjustedSection> adjustedSections = confirmDraft.toAdjustedSections()
  3. List<Section> sections = sectionManager.confirm(materialId, adjustedSections)
       Draft adjustedDraft = Draft.of(조정한 회차마다 DraftSection.fromMember)
       adjustedDraft.confirm(materialId)        (규칙을 어기면 DEFAULT_VALIDATION_FAILED)
       sectionRepository.saveAll(sections)
       publishEvent(SectionsConfirmedEvent(materialId))   받는 쪽은 같은 트랜잭션에서 받는다
  → ConfirmedMaterial.of(material, sections)

DraftManager.startResplit(memberId, materialId, splitMethod)              쓰기 트랜잭션
  자료를 잠가 읽는다. 나머지는 #84와 같다
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 도메인 (`material/domain`) | `Material.confirm()` | DRAFT이면 CONFIRMED로 바꾸고 실패 이유를 없앤다. 아니면 `CustomException(MATERIAL_NOT_DRAFT)` |
| 도메인 (`section/domain`) | `DraftSection.fromMember(title, keywords, content)` | 회원이 조정한 회차. 제목과 키워드의 앞뒤 공백을 지운다. 규칙은 검사하지 않는다 |
| 도메인 (`section/domain`) | `Draft.confirm(materialId)` | 목록의 규칙(R-SECTION-3, R-SECTION-8, R-SECTION-12)을 검사하고 회차를 순서 1부터 만든다(R-SECTION-1). 검사를 모두 끝낸 뒤에 만든다 |
| 도메인 (`section/domain`) | `Section.confirm(materialId, sectionOrder, draftSection)` | 회차 하나의 규칙(R-SECTION-4, R-SECTION-5, R-SECTION-6)을 검사하고 글자 수를 센다. 글은 `SectionText` 하나로 갖는다. #95의 `confirm`(글자 수를 받는 시그니처)을 바꾼다 |
| 도메인 (`section/domain`) | `SectionsConfirmedEvent(materialId)` record | 확정 이벤트 (ADR-0008) |
| 구현 (`section/implement`) | `DraftManager.confirm(memberId, materialId)` | 회원의 자료를 잠가 읽고 `material.confirm()`을 부른다. 쓰기 트랜잭션 |
| 구현 (`section/implement`) | `AdjustedSection(title, keywords, content)` record | 회원이 조정한 회차 하나. `toDraftSection()`이 `DraftSection.fromMember`로 초안의 회차를 만든다 |
| 구현 (`section/implement`) | `SectionManager.confirm(materialId, adjustedSections)` | 조정한 회차로 초안을 만들어 확정하고, 회차를 저장하고 확정 이벤트를 낸다. 쓰기 트랜잭션. 초안은 구현 계층이 만든다(2026-12-10 사용자 결정) |
| 인프라 (`material/infrastructure`) | `MaterialRepository.findWithLockByIdAndMemberIdAndStatus` | `@Lock(PESSIMISTIC_WRITE)`로 그 행을 잠가 읽는다 |
| 응용 (`section/application`) | `SectionService.confirm` | 구현 계층의 호출 둘을 함께 저장하므로 `@Transactional`을 선언한다 |
| 응용 (`section/application/dto`) | `ConfirmDraft(materialId, sections)` record, 안의 `ConfirmSection(title, keywords, content)` record | 확정의 입력. 경로의 자료 id와 본문의 목록을 합친다. `toAdjustedSections()`가 구현 계층의 `AdjustedSection` 목록을 만든다 |
| 응용 (`section/application/dto`) | `ConfirmedMaterial(material, sections)` record | 확정의 결과. 자료와 저장한 회차 |
| 표현 (`section/presentation`) | `SectionController.confirm`, `SectionControllerDocs` | `POST /materials/{materialId}/confirmation`, 200 |
| 표현 (`section/presentation/dto`) | `SectionConfirmRequest(sections)`, 안의 `SectionRequest(title, keywords, content)`, `SectionConfirmResponse(materialId, status, sectionCount)` | 값이 있는지만 검사한다(`@NotNull`, `@Valid`). `toConfirmDraft(materialId)` |

- 검사의 순서: 자료의 처리 상태(409)가 목록의 규칙(400)보다 먼저다. 목록의 규칙은 회차가 없는지, 회차마다의 규칙(제목, 글, 키워드), 회차마다의 분량, 합의 순서로 본다. 빈 글에는 어떤 키워드도 없으므로 글을 키워드보다 먼저 본다(AC-6).
- 키워드가 글에 있는지와 같은 키워드인지는 #82의 AI 키워드처럼 NFC로 합친 글자로 견준다.
- 로그: `[SectionManager] 회차 확정 - materialId={}, sectionCount={}`. 제목, 키워드, 글은 남기지 않는다.
- 잠그는 조회는 확정과 다시 나누기만 쓴다. 조회 API(`MaterialReader`)는 잠그지 않는다.
