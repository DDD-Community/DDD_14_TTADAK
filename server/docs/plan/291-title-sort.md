# Plan: 자료 목록의 한글 이름순 정렬 수정

- 상태: 승인
- spec: `docs/spec/291-title-sort.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `material.title`의 정렬 규칙을 바꾸는 마이그레이션 | AC-1, AC-2, AC-3, AC-4, AC-5 (`MaterialReaderTest`) |
| 2 | 로컬 실행이 JPA가 테이블을 만든 뒤에 같은 SQL 파일을 실행한다 | `bootRun` 뒤 로컬 DB의 `material.title`이 `korean_natural`을 쓰는지 직접 확인. 두 번째 실행도 뜨는지 확인 |
| 3 | 계약과 `MaterialControllerDocs`의 `TITLE` 설명 | 두 설명이 같은지 확인. PR 본문에 프론트의 확인 요청을 적는다 |

## 구조
- 새 클래스는 없다. `MaterialSort.TITLE`은 지금처럼 `title` 오름차순, `id` 내림차순이고, 차례는 칼럼의 정렬 규칙이 정한다.
- 로컬 실행: `application-local.yml`의 `spring.sql.init`이 마이그레이션 파일을 가리킨다. SQL은 한 곳에만 두고, 여러 번 실행해도 되게(`IF NOT EXISTS`) 쓴다.
