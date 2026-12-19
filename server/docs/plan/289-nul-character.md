# Plan: NUL 문자가 있는 자료의 저장 실패 수정

- 상태: 승인
- spec: `docs/spec/289-nul-character.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | NUL 문자를 지우는 `shared`의 클래스를 만들고, `TextCleaner`가 먼저 부른다 | AC-1: `TextCleaner`가 NUL만 빼고 나머지를 그대로 둔다. NUL과 공백만 있는 글은 빈 글이다. DB를 쓰는 글 뽑기 흐름에서 8KB 뒤에 NUL이 있는 txt가 `SPLITTING`이 되고 원문과 글자 수에 NUL이 없다 |
| 2 | 붙여넣기 확인 | AC-2: DB를 쓰는 테스트에서 NUL이 있는 글이 저장된다. NUL을 빼면 30자보다 짧은 글은 `MATERIAL_TEXT_TOO_SHORT`다 |
| 3 | `Material`의 올리기, 붙여넣기, 이름 바꾸기가 이름의 NUL을 지운 뒤 검사한다 | AC-3: 세 행위의 이름에서 NUL이 빠진다. NUL을 빼면 30자인 이름은 통과한다. AC-4: NUL만 있는 이름은 `title` 검증 오류다 |
| 4 | `DraftSection.adjusted`가 제목, 키워드, 글의 NUL을 지운다 | AC-5: 도메인 테스트로 세 값에서 NUL이 빠진다. DB를 쓰는 확정 테스트에서 회차와 문장에 NUL이 없이 저장된다 |
| 5 | `openapi.yml`과 `SectionConfirmRequest`의 글 설명을 고친다 | 문서 (테스트 없음) |

## 구조
- 새 클래스: `shared/text/NulCharacters`. 글에서 NUL 문자를 지우는 정적 메서드 하나를 갖는다.
- 부르는 곳: `TextCleaner.clean`(파일에서 뽑은 글, 붙여넣은 글), `PdfLine.normalized`(PDF의 줄, 스캔 판정과 깨진 글자 비율보다 먼저), `Material`(자료 이름), `DraftSection.adjusted`(확정 요청의 회차).
- 서비스의 호출 순서, 구현 계층 클래스, DTO의 묶음, 트랜잭션은 바뀌지 않는다.
