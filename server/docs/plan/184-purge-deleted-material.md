# Plan: 삭제한 자료의 정리

- 상태: 승인
- spec: `docs/spec/184-purge-deleted-material.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `SectionsPurgedEvent(sectionIds)`, 학습 기록과 문장 기록을 지우는 저장소 쿼리, `StudyRecordManager.purge(sectionIds)`, `study/listener/SectionsPurgedListener` | 구현 계층 테스트: AC-1 (그 회차의 학습 기록과 그 학습 기록의 문장 기록의 행이 DB에 없다). AC-4 (다른 회차의 학습 기록과 문장 기록은 그대로다) |
| 2 | `MaterialsPurgedEvent(materialIds)`, 회차와 문장을 지우는 저장소 쿼리, `SectionManager.purge(materialIds)`, `section/listener/MaterialsPurgedListener` | 구현 계층 테스트: AC-1 (그 자료들의 회차와 그 회차의 문장의 행이 DB에 없다. 낸 이벤트에 그 회차의 id 전부가 담긴다). AC-4 (다른 자료의 회차와 문장은 그대로다). AC-5 (회차가 없는 자료이면 이벤트를 내지 않는다) |
| 3 | `MaterialPurgeProperties(retention)`, 정리할 자료의 id를 찾는 쿼리, 자료 본문을 지우는 쿼리, `MaterialManager.purgeDeleted(now)`, `application.yml`의 보관 기간(임시값 30일) | 구현 계층 테스트: AC-1 (자료와 자료 본문의 행이 DB에 없다. 낸 이벤트에 자료의 id 전부가 담긴다). AC-2 (지운 시각이 지금 시각에서 보관 기간을 뺀 시각보다 1초 늦은 자료는 남고, 그 시각과 같은 자료와 1초 이른 자료는 없다. 테스트는 설정의 보관 기간으로 시각을 계산해, 값이 바뀌어도 통과한다). AC-3 (삭제 상태가 아닌 오래된 자료는 남고 이벤트를 내지 않는다). AC-4 (정리하지 않을 자료와 그 자료의 자료 본문은 그대로다). AC-5 (자료 본문이 없는 EXTRACTING 자료도 지운다. 처리 상태와 실패 이유를 보지 않으므로 대표 하나) |
| 4 | 세 도메인의 연결 | 구현 계층 통합 테스트: AC-1 (확정한 자료를 정리하면 자료, 자료 본문, 회차, 문장, 학습 기록, 문장 기록의 행이 모두 DB에 없다. 세 도메인이 이벤트로 이어지는 것을 확인한다). AC-6 (회차 정리 이벤트를 받는 fake가 실패하면 여섯 가지의 행이 모두 그대로다. 자료 정리 이벤트를 받는 쪽의 실패도 같은 트랜잭션을 지나므로 대표 하나) |
| 5 | `material/scheduler/MaterialPurgeScheduler` | AC-7 ([문서]. `@Scheduled`의 cron은 Spring의 기능이라 테스트하지 않는다. 승인 ② 화면 검사가 `MaterialPurgeScheduler.java`의 cron 줄을 근거로 받는다) |

- 작업 4의 AC-1은 `MaterialManager` 하나만 부르지만 통합 테스트로 둔다. 정리가 리스너 둘을 지나 세 도메인의 컴포넌트로 이어지는 것은 이 테스트만 확인한다.
- 작업 4의 AC-6은 회차 정리 이벤트를 기록하고 시키면 실패하는 fake 리스너를 통합 테스트의 설정에 더해 쓴다(#174의 `FakeSectionsDeletedListener`와 같은 방식).
- 테스트는 시각을 인자로 넘긴다. `application-test.yml`이 스케줄러를 꺼 두어 테스트의 데이터를 바꾸지 않는다.

## 구조
```
@Scheduled(cron = "0 0 0 * * *", zone = "Asia/Seoul")
material/scheduler/MaterialPurgeScheduler.purgeDeletedMaterials()
  → materialManager.purgeDeleted(LocalDateTime.now())

MaterialManager.purgeDeleted(LocalDateTime now)                 쓰기 트랜잭션 (@Transactional)
  1. LocalDateTime purgeBefore = now - properties.retention()
  2. List<Long> materialIds = 삭제 상태이고 지운 시각이 purgeBefore와 같거나 이른 자료의 id
  3. 없으면 끝낸다
  4. 그 자료들의 자료 본문 행을 지운다
  5. 그 자료들의 행을 지운다
  6. publishEvent(MaterialsPurgedEvent(materialIds))             받는 쪽은 같은 트랜잭션에서 받는다

section/listener/MaterialsPurgedListener  (@EventListener)
  → sectionManager.purge(event.materialIds())                    같은 트랜잭션
       그 자료들의 회차 id를 읽는다. 없으면 끝낸다
       그 회차들의 문장 행을 지운다
       그 회차들의 행을 지운다
       publishEvent(SectionsPurgedEvent(sectionIds))

study/listener/SectionsPurgedListener  (@EventListener)
  → studyRecordManager.purge(event.sectionIds())                 같은 트랜잭션
       그 회차들의 학습 기록에 딸린 문장 기록 행을 지운다
       그 회차들의 학습 기록 행을 지운다
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 도메인 (`material/domain`) | `MaterialsPurgedEvent(materialIds)` record | 자료 정리 이벤트 (ADR-0008) |
| 도메인 (`section/domain`) | `SectionsPurgedEvent(sectionIds)` record | 회차 정리 이벤트 (ADR-0008) |
| 구현 (`material/implement`) | `MaterialManager.purgeDeleted(now)`, `MaterialPurgeProperties(retention)` | 정리할 자료를 찾아 정리 이벤트를 내고, 자료 본문과 자료의 행을 지운다. 쓰기 트랜잭션. 보관 기간은 `@EnableConfigurationProperties`로 받는다 |
| 구현 (`section/implement`) | `SectionManager.purge(materialIds)` | 자료들의 회차와 문장의 행을 지우고 회차 정리 이벤트를 낸다. 쓰기 트랜잭션 |
| 구현 (`study/implement`) | `StudyRecordManager.purge(sectionIds)` | 회차들의 학습 기록과 문장 기록의 행을 지운다. 쓰기 트랜잭션 |
| 리스너 (`section/listener`) | `MaterialsPurgedListener` | 자료 정리 이벤트를 같은 트랜잭션에서 받아 `SectionManager.purge`를 부른다 |
| 리스너 (`study/listener`) | `SectionsPurgedListener` | 회차 정리 이벤트를 같은 트랜잭션에서 받아 `StudyRecordManager.purge`를 부른다 |
| 스케줄러 (`material/scheduler`) | `MaterialPurgeScheduler` | 매일 자정(KST)에 현재 시각을 넘겨 `MaterialManager.purgeDeleted`를 부른다. 업무 규칙을 판단하지 않는다 |
| 인프라 (`material`, `section`, `study`의 `infrastructure`) | 저장소의 쿼리 | 정리할 자료의 id를 읽는 쿼리 하나, 행을 지우는 쿼리 다섯(자료 본문, 문장, 회차, 문장 기록, 학습 기록). 자료의 행은 `deleteAllByIdInBatch`로 지운다. 행을 엔티티로 읽지 않는다 |

- 서비스와 DTO는 없다. 스케줄러가 구현 계층을 바로 부른다(`docs/architecture.md`의 "계층").
- 지우는 순서의 근거: 엔티티 사이에 연관관계가 없고 id로만 가리킨다(`.claude/rules/conventions.md`의 "엔티티"). 회차 도메인이 회차의 id를 먼저 읽고 이벤트를 낸 뒤 지운다. 학습 도메인은 그 id로 학습 기록을 찾는다.
- 회차와 학습 기록은 삭제 상태인지 보지 않고 자료와 회차의 id로 지운다. 정리하는 자료의 행은 이미 삭제 상태다.
- 로그: `[MaterialManager] 삭제한 자료 정리 - materialCount={}`, `[SectionManager] 회차 정리 - sectionCount={}`, `[StudyRecordManager] 학습 기록 정리 - sectionCount={}`.
