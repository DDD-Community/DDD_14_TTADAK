# Plan: 자료 이름 바꾸기

- 상태: 승인
- spec: `docs/spec/173-material-rename.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `ErrorCode.MATERIAL_PROCESSING`(409)과 `Material.rename(String title)` | 도메인 단위 테스트. DRAFT, CONFIRMED, FAILED인 자료의 이름이 바뀐다(AC-1). 앞뒤 공백을 지운 이름으로 바뀐다(AC-2). EXTRACTING, SPLITTING, REFINING인 자료는 `MATERIAL_PROCESSING`으로 거절되고 이름이 그대로다(AC-5, R-MAT-11). 규칙을 어긴 이름(대표 값 하나)은 `title`의 검증 오류로 거절되고 이름이 그대로다(AC-3). 이름의 경계(빈 값, 공백, 1자, 30자, 31자)는 `MaterialTest`의 올리기 테스트가 같은 검사로 이미 확인하므로 새 테스트를 쓰지 않고, 그 테스트의 `@Covers`에 `173:AC-3`을 더한다 |
| 2 | `MaterialManager.rename(memberId, materialId, title)` | 구현 계층 테스트(실제 DB). 바꾼 뒤 DB에서 다시 읽은 자료의 이름이 바뀐 이름이다(AC-1). 같은 회원의 다른 자료와 같은 이름으로 바뀌고 두 자료의 이름이 같다(AC-4). 다른 회원의 자료와 삭제된 자료는 `DEFAULT_NOT_FOUND`로 거절되고 DB의 이름이 그대로다(AC-6) |
| 3 | `MaterialService.rename`과 입력 DTO `RenameMaterial` | 구현 계층 하나에 넘기기만 해서 응용 계층 통합 테스트를 쓰지 않는다. 동시성은 작업 5가 확인한다 |
| 4 | `MaterialController.rename`, `MaterialControllerDocs`, `MaterialRenameRequest`, `MaterialRenameResponse` | 표현 계층 테스트. 200과 `materialId`, `title`(AC-1의 응답). 넘기는 값(인증한 회원의 id와, 경로의 자료 id와 본문의 이름을 합친 `RenameMaterial`). `title`이 없는 본문은 400, 필드 `title`이고 서비스를 부르지 않는다(요청의 검증이 걸려 있는 것). 서비스가 `MATERIAL_PROCESSING`으로 거절하면 409와 그 코드다(AC-5의 응답) |
| 5 | 이름 바꾸기와 확정의 동시성 테스트 | 응용 계층 통합 테스트(`SectionServiceConcurrencyTest`). `MaterialService.rename`과 `SectionService.confirm`을 `CountDownLatch`로 동시에 시작하는 일을 여러 번 되풀이한다. 두 요청이 모두 성공하고, DB에서 읽은 자료의 처리 상태가 CONFIRMED이고 이름이 바뀐 이름이다(AC-7, R-MAT-6) |

- 없는 자료의 거절은 따로 확인하지 않는다. 없는 자료와 다른 회원의 자료를 같은 조회 한 줄이 거절한다.
- E2E 테스트는 두지 않는다. 자료를 올려 확정하는 여정은 #158이 만든다.
- 작업 5는 회차 쪽 테스트에 둔다. 회차 도메인이 자료 도메인을 참조하고(`docs/architecture.md`의 "도메인"), 초안인 자료와 확정 입력을 만드는 준비가 그 테스트에 있다.

## 구조
```
MaterialController.rename(@AuthMember Long memberId, @PathVariable Long materialId, MaterialRenameRequest)
  → MaterialService.rename(memberId, RenameMaterial)   트랜잭션 없음 (구현 계층의 호출이 하나)
      1. return materialManager.rename(memberId, renameMaterial.materialId(), renameMaterial.title())   @Transactional
  ← MaterialRenameResponse.from(Material)
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 표현 (`material/presentation`) | `MaterialController`, `MaterialControllerDocs` | 이름 바꾸기 API. 경로 `PATCH /materials/{materialId}`. 인증한 회원의 id는 `@AuthMember`로 받는다 |
| 표현 (`material/presentation/dto`) | `MaterialRenameRequest(title)` | 요청과 검증. `title`은 필수다(`@NotNull`, 메시지는 `MaterialUploadRequest`와 같다). `toRenameMaterial(materialId)`로 입력 DTO를 만든다 |
| 표현 (`material/presentation/dto`) | `MaterialRenameResponse(materialId, title)` | 응답. `from(Material)`로 만든다 |
| 응용 (`material/application`) | `MaterialService.rename` | 흐름. 자료 엔티티를 돌려준다 |
| 응용 (`material/application/dto`) | `RenameMaterial(materialId, title)` | 이름을 바꿀 자료와 새 이름. `of(materialId, title)`로 만든다. 요청한 회원의 id는 담지 않고 따로 넘긴다 |
| 구현 (`material/implement`) | `MaterialManager.rename(Long memberId, Long materialId, String title)` | 하나의 트랜잭션. 회원의 삭제되지 않은 자료를 잠가 읽고(`MaterialRepository.findWithLockByIdAndMemberIdAndStatus`에 `ACTIVE`를 넘긴다) `Material.rename`을 부른다. 자료가 없으면 `DEFAULT_NOT_FOUND`다. 변경은 트랜잭션이 끝날 때 저장된다 |
| 도메인 (`material/domain`) | `Material.rename(String title)` | 처리 중이면 `MATERIAL_PROCESSING`으로 거절한다(R-MAT-11). 이름을 올리기와 같은 검사로 확인하고(R-MAT-1) 앞뒤 공백을 지운 이름으로 바꾼다. 검사를 모두 끝낸 다음에 이름을 바꾼다 |

- 잠가 읽기는 확정과 다시 나누기(`DraftManager.confirm`, `DraftManager.startResplit`)가 쓰는 조회와 같다. 세 요청은 같은 자료에서 차례로 처리된다. 자료의 저장은 모든 칼럼을 다시 쓰므로, 잠그지 않으면 나중에 저장한 요청이 다른 요청이 바꾼 처리 상태나 이름을 지운다.
- 다시 나누기와 겹치는 경우는 따로 테스트하지 않는다. 확정과 같은 잠금 조회를 지난다.
- 인프라 계층에 새 메서드를 더하지 않는다.
- 이름의 중복은 확인하지 않는다(HOM-04 자료 이름 바꾸기).
- 로그는 `[MaterialManager] 자료 이름 바꾸기 - materialId={}, memberId={}`다. 이름은 남기지 않는다.
- 표현 계층 테스트의 인증한 회원은 Spring Security 테스트의 JWT 인증(`.with(jwt())`)으로 넣는다.
