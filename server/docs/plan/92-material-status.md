# Plan: 자료 처리 상태 조회하기

- 상태: 승인
- spec: `docs/spec/92-material-status.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `MaterialFixture`가 처리 상태와 실패 이유를 받아 채운다 | (테스트 도우미라 테스트를 두지 않는다) |
| 2 | 자료가 마지막 나누기 성공 여부와 응답할 실패 이유를 답한다 | 도메인 단위 테스트. 성공 여부: EXTRACTING·SPLITTING은 없음, 실패 이유가 없는 DRAFT·CONFIRMED는 참, SPLIT_FAILED인 DRAFT·FAILED는 거짓(AC-1~AC-4). 응답할 실패 이유: FAILED는 그 실패 이유, SPLIT_FAILED인 DRAFT는 없음(AC-3, AC-4) |
| 3 | `MaterialReader`가 회원의 자료를 찾는다 | 구현 계층 테스트(실제 DB). 자기 자료를 찾는다. 다른 회원의 자료와 삭제된 자료는 `DEFAULT_NOT_FOUND`로 거절한다(AC-6) |
| 4 | `MaterialService`, `MaterialController`, `MaterialControllerDocs`, 응답 DTO | 표현 계층 테스트. 200과 `status`, `isSplitSucceeded`, `failureReason`, `failedFileName`의 값. `null`인 필드도 응답에 있다(AC-1, AC-5) |

- 서비스의 통합 테스트는 두지 않는다. 서비스가 `MaterialReader` 하나에 넘기기만 한다(`.claude/rules/testing.md`의 "테스트의 역할").
- E2E 테스트는 두지 않는다. 자료를 올리는 API가 없어 이 API를 넣을 여정이 아직 없다.

## 구조
- 표현: `MaterialController.findStatus(memberId, materialId)` → `MaterialService.findStatus` → `MaterialStatusResponse.from(material)`
- 응용: `MaterialService.findStatus(memberId, materialId)`가 `MaterialReader`로 자료를 찾아 엔티티를 돌려준다. 트랜잭션은 열지 않는다.
- 구현: `MaterialReader.findOfMember(memberId, materialId)`가 `MaterialRepository.findByIdAndMemberIdAndStatus(materialId, memberId, ACTIVE)`로 찾는다. 없으면 `DEFAULT_NOT_FOUND`를 던진다.
- 도메인: `Material`이 마지막 나누기 성공 여부와 응답할 실패 이유를 스스로 답한다. 응답 DTO는 판단하지 않고 값만 옮긴다.
- 응답 DTO: `MaterialStatusResponse(status, isSplitSucceeded, failureReason, failedFileName)`. `failedFileName`은 늘 `null`이다.
