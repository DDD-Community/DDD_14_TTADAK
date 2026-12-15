# Plan: 서버 배포 전에 검사 성공 기다리기

- 상태: 승인
- spec: `docs/spec/271-cd-waits-for-ci.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `git mv`로 `server.yml`을 `server-ci.yml`로 바꾸고, `name`, 트리거, 자기 경로를 고친다 | [문서] AC-1 |
| 2 | `server-cd.yml`에 `server-ci`를 부르는 작업 `ci`를 더하고, `image`에 `needs: ci`를 둔다. 워크플로 수준의 `permissions`는 작업 수준으로 옮긴다 | [문서] AC-2, AC-3 |
| 3 | `rhysd/actionlint` 이미지로 두 파일을 검사한다 | 실행으로 확인한다. 지적이 없다 (AC-4) |
| 4 | PR을 만들고 검사를 본다. 병합 뒤 할 일(`main`의 `server-cd` 실행에서 검사 뒤에 이미지 작업이 도는지, 따로 도는 `server-ci` 실행이 없는지 확인)을 PR 본문에 적는다 | 실행으로 확인한다 (AC-5) |

워크플로는 테스트로 확인하지 않는다. 검사가 실패했을 때 이미지 작업이 돌지 않는 것은 GitHub Actions의 `needs` 동작이라, 파일의 내용으로 확인한다(AC-2).

## 구조
Java 클래스, 서비스, DTO, 트랜잭션은 없다.

```
pull_request ─→ server-ci
push(main)   ─→ server-cd: ci(server-ci 호출) ─→ image
```
