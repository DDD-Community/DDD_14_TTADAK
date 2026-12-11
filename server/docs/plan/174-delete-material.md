# Plan: 자료 삭제

- 상태: 승인
- spec: `docs/spec/174-delete-material.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `MaterialDeletedEvent(materialId, deletedAt)`, 자료 본문을 삭제 상태로 바꾸는 저장소 쿼리, `MaterialManager.delete(memberId, materialId, now)` | 구현 계층 테스트: AC-1 (DB의 자료와 자료 본문이 삭제 상태이고 지운 시각이 넘긴 시각이다. 처리 상태와 실패 이유는 그대로다. 낸 이벤트에 자료의 id와 지운 시각이 담긴다). AC-2 (다른 자료와 그 자료 본문은 삭제 상태가 아니다). AC-3 (자료 본문이 없는 EXTRACTING 자료도 지운다. 삭제는 처리 상태를 보지 않으므로 대표 하나). AC-6 (다른 회원의 자료는 `DEFAULT_NOT_FOUND`이고 삭제 상태가 아니다. 없는 자료와 지워진 자료는 같은 조회 조건이라 대표 하나) |
| 2 | `SectionsDeletedEvent(sectionIds, deletedAt)`, 회차와 문장을 삭제 상태로 바꾸는 저장소 쿼리, `SectionManager.delete(materialId, deletedAt)`, `section/listener/MaterialDeletedListener` | 구현 계층 테스트: AC-1 (DB에서 그 자료의 회차와 그 회차의 문장이 삭제 상태이고 지운 시각이 넘긴 시각이다. 낸 이벤트에 그 회차의 id 전부와 지운 시각이 담긴다). AC-2 (다른 자료의 회차와 문장은 삭제 상태가 아니다). AC-3 (회차가 없는 자료이면 이벤트를 내지 않는다) |
| 3 | 학습 기록과 문장 기록을 삭제 상태로 바꾸는 저장소 쿼리, `StudyRecordManager.delete(sectionIds, deletedAt)`, `study/listener/SectionsDeletedListener` | 구현 계층 테스트: AC-1 (DB에서 그 회차의 학습 기록과 그 학습 기록의 문장 기록이 삭제 상태이고 지운 시각이 넘긴 시각이다). AC-2 (다른 회차의 학습 기록과 문장 기록은 삭제 상태가 아니다) |
| 4 | 지운 자료의 회차 나누기: `SplitSourceReader.find`가 지운 자료이면 빈 값을 돌려준다. `DraftManager.complete`와 `fail`이 자료를 잠가 읽고, 지운 자료이면 결과를 버린다. `SectionService.splitDraft`가 빈 값이면 끝낸다 | 구현 계층 테스트: AC-4 (`SplitSourceReader.find`가 지운 자료에 빈 값을 돌려준다). AC-5 (지운 자료에 `complete`를 부르면 오류가 없고 자료 본문의 초안과 자료의 처리 상태가 그대로다. `fail`도 같다). 응용 계층 통합 테스트: AC-4 (지운 자료의 `splitDraft`는 fake AI가 받은 요청이 없고 오류가 없다). AC-5 (fake AI가 정제 요청의 응답을 붙잡은 동안 자료를 지우고 응답을 풀면, `splitDraft`가 오류 없이 끝나고 자료와 자료 본문은 삭제 상태, 처리 상태는 REFINING, 초안은 그대로다. AUTO의 성공과 실패는 같은 `complete`와 `fail`을 지나므로 구현 계층 테스트가 맡는다) |
| 5 | `MaterialService.delete(memberId, materialId)` | 응용 계층 통합 테스트: AC-1 (확정한 자료를 지우면 자료, 자료 본문, 회차, 문장, 학습 기록, 문장 기록이 모두 삭제 상태이고 지운 시각이 같다. 세 도메인이 이벤트로 이어지는 것을 확인한다). AC-7 (회차 삭제 이벤트를 받는 fake가 실패하면 여섯 가지가 모두 삭제 상태가 아니다. 삭제 이벤트를 받는 쪽의 실패도 같은 트랜잭션을 지나므로 대표 하나). AC-8 (확정과 삭제를 동시에 시작한다. 삭제는 성공하고, 확정은 성공하거나 `DEFAULT_NOT_FOUND`다. 끝난 뒤 자료는 삭제 상태이고 그 자료에 삭제 상태가 아닌 회차와 문장이 없다). AC-9 (SPLITTING인 자료의 `splitDraft`와 삭제를 동시에 시작한다. 둘 다 오류가 없고, 끝난 뒤 자료와 자료 본문은 삭제 상태다) |
| 6 | `MaterialController.delete`, `MaterialControllerDocs` | 표현 계층 테스트: AC-1 (200과 `result` SUCCESS, `data` null. 서비스가 받은 회원의 id와 자료의 id가 요청의 값이다). 거절은 작업 1이 맡는다 |
| 7 | 구현이 계약과 같은지 확인한다 | `/v3/api-docs`의 `DELETE /materials/{materialId}`가 #171(PR #180)의 계약과 같다 (사람이 확인) |

- 401은 인증 필터가 하므로 이 API의 테스트를 두지 않는다.
- 작업 5의 AC-1은 서비스가 컴포넌트 하나(`MaterialManager`)만 부르지만 통합 테스트로 둔다. 삭제가 리스너 둘을 지나 세 도메인의 컴포넌트로 이어지는 것은 이 테스트만 확인한다.
- 작업 5의 AC-7은 회차 삭제 이벤트를 기록하고 시키면 실패하는 fake 리스너를 통합 테스트의 설정에 더해 쓴다(`FakeSectionsConfirmedListener`와 같은 방식).
- 작업 5의 AC-9는 잠금을 빼도 대부분 통과한다. 겹치는 시간이 수 밀리초라 테스트가 겹침을 매번 만들지 못한다. 이 테스트는 red를 확인하지 못하고, 끝난 뒤의 상태(불변식)만 확인한다.
- 자료가 없을 때 `DEFAULT_INTERNAL_ERROR`를 기대하는 `DraftManager`와 `SplitSourceReader`의 기존 테스트는 이 spec의 AC-4, AC-5에 맞춰 바꾼다. 자료는 있는데 자료 본문이 없는 경우는 그대로 `DEFAULT_INTERNAL_ERROR`다.

## 구조
```
DELETE /api/materials/{materialId}
MaterialController.delete(memberId, materialId)
  → materialService.delete(memberId, materialId)
  → 200 ApiResponse.success()

MaterialService.delete(Long memberId, Long materialId)
  1. LocalDateTime now = 현재 시각
  2. materialManager.delete(memberId, materialId, now)            쓰기 트랜잭션 (@Transactional)
       자료를 잠가 읽는다 (없으면 DEFAULT_NOT_FOUND)
       material.delete(now)                    (BaseEntity의 삭제. 처리 상태를 보지 않는다)
       자료 본문을 삭제 상태로 바꾼다
       publishEvent(MaterialDeletedEvent(materialId, now))        받는 쪽은 같은 트랜잭션에서 받는다

section/listener/MaterialDeletedListener  (@EventListener)
  → sectionManager.delete(event.materialId(), event.deletedAt())  같은 트랜잭션
       삭제 상태가 아닌 회차의 id를 읽는다. 없으면 끝낸다
       그 회차의 문장을 삭제 상태로 바꾼다
       그 회차를 삭제 상태로 바꾼다
       publishEvent(SectionsDeletedEvent(sectionIds, deletedAt))

study/listener/SectionsDeletedListener  (@EventListener)
  → studyRecordManager.delete(event.sectionIds(), event.deletedAt())   같은 트랜잭션
       그 회차의 학습 기록의 문장 기록을 삭제 상태로 바꾼다
       그 회차의 학습 기록을 삭제 상태로 바꾼다

SectionService.splitDraft(materialId, splitMethod)                 트랜잭션 없음 (지금과 같다)
  1. Optional<SplitSource> splitSource = splitSourceReader.find(materialId)
       지운 자료이면 빈 값. 자료는 있는데 자료 본문이 없으면 DEFAULT_INTERNAL_ERROR
  2. 빈 값이면 끝낸다 (AI에 요청하지 않는다)
  3. 나머지는 지금과 같다: draftMaker로 초안을 만들고 draftManager.complete나 fail을 부른다
       complete, fail: 자료를 잠가 읽는다. 지운 자료이면 결과를 버리고 끝낸다
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 도메인 (`material/domain`) | `MaterialDeletedEvent(materialId, deletedAt)` record | 삭제 이벤트 (ADR-0008) |
| 도메인 (`section/domain`) | `SectionsDeletedEvent(sectionIds, deletedAt)` record | 회차 삭제 이벤트 (ADR-0008) |
| 구현 (`material/implement`) | `MaterialManager.delete(memberId, materialId, now)` | 회원의 자료를 잠가 읽고 지우고, 자료 본문을 삭제 상태로 바꾸고, 삭제 이벤트를 낸다. 쓰기 트랜잭션 |
| 구현 (`section/implement`) | `SectionManager.delete(materialId, deletedAt)` | 자료의 회차와 그 회차의 문장을 삭제 상태로 바꾸고 회차 삭제 이벤트를 낸다. 쓰기 트랜잭션 |
| 구현 (`section/implement`) | `SplitSourceReader.find(materialId)` | 반환 타입을 `Optional<SplitSource>`로 바꾼다. 지운 자료이면 빈 값이다 |
| 구현 (`section/implement`) | `DraftManager.complete`, `DraftManager.fail` | 자료를 잠가 읽는다. 지운 자료이면 로그를 남기고 끝낸다. 지금은 `DEFAULT_INTERNAL_ERROR`를 던진다 |
| 구현 (`study/implement`) | `StudyRecordManager.delete(sectionIds, deletedAt)` | 회차의 학습 기록과 그 학습 기록의 문장 기록을 삭제 상태로 바꾼다. 쓰기 트랜잭션. 학습 도메인의 첫 구현 계층 클래스다 |
| 리스너 (`section/listener`) | `MaterialDeletedListener` | 삭제 이벤트를 같은 트랜잭션에서 받아 `SectionManager.delete`를 부른다 |
| 리스너 (`study/listener`) | `SectionsDeletedListener` | 회차 삭제 이벤트를 같은 트랜잭션에서 받아 `StudyRecordManager.delete`를 부른다 |
| 인프라 (`material`, `section`, `study`의 `infrastructure`) | 저장소의 일괄 갱신 쿼리 다섯, 회차의 id를 읽는 쿼리 하나, 회원 조건이 없는 잠그는 조회 하나 | 일괄 갱신 쿼리는 자료 본문, 회차, 문장, 학습 기록, 문장 기록의 `status`, `deletedAt`, `updatedAt`을 엔티티를 읽지 않고 바꾼다. 삭제 상태가 아닌 행만 바꾼다. 잠그는 조회는 `DraftManager.complete`와 `fail`이 쓴다 |
| 응용 (`material/application`) | `MaterialService.delete` | 현재 시각을 읽어 넘긴다. 구현 계층의 호출이 하나라 `@Transactional`을 선언하지 않는다 |
| 응용 (`section/application`) | `SectionService.splitDraft` | 원문이 빈 값이면 끝낸다 |
| 표현 (`material/presentation`) | `MaterialController.delete`, `MaterialControllerDocs` | `DELETE /materials/{materialId}`, 200. 입력 DTO 없이 회원의 id와 자료의 id를 그대로 넘긴다 |

- `MaterialManager.delete`의 잠그는 조회는 확정과 다시 나누기가 쓰는 `MaterialRepository.findWithLockByIdAndMemberIdAndStatus`다. 삭제가 먼저 커밋되면 기다리던 확정과 다시 나누기는 자료를 찾지 못해 404다.
- 자료는 엔티티의 행위(`BaseEntity.delete`)로 지운다. 나머지 다섯은 일괄 갱신 쿼리로 지운다. 문장 기록은 자료 하나에 수천 행이 되고, 자료 본문과 회차는 글이 커서 엔티티로 읽지 않는다.
- 회차 도메인이 회차 삭제 이벤트를 따로 내는 까닭: 학습 도메인은 회차만 참조하고 자료를 참조하지 않는다(`docs/architecture.md`의 "도메인").
- `DraftManager.java`는 PR #156도 고친다. 먼저 병합된 쪽을 뒤의 PR이 반영한다.
- 로그: `[MaterialManager] 자료 삭제 - materialId={}, memberId={}`, `[SectionManager] 회차 삭제 - materialId={}, sectionCount={}`, `[StudyRecordManager] 학습 기록 삭제 - sectionCount={}`, `[DraftManager] 지운 자료의 회차 나누기 결과 버림 - materialId={}`.
