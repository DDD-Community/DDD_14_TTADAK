# Plan: 확정한 회차의 문장 만들기

- 상태: 승인
- spec: `docs/spec/149-section-sentences.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `Sentence`: `typingText`를 지우고 `paragraphSeq`를 더한다. `confirm(sectionId, seq, paragraphSeq, text, clozeRanges)`가 글자 수를 스스로 센다. `SentenceFixture`를 맞춘다 | 도메인 단위 테스트: AC-3 (글자 수가 문장의 글의 글자 수다). 저장소 테스트: AC-16 (같은 회차, 같은 순번의 문장 둘은 DB가 거절한다. 다른 회차의 같은 순번은 저장된다) |
| 2 | `SentenceSplitter.split(paragraph)`: 문단 하나를 문장의 글 목록으로 나눈다. 끝 부호로 끊고, 90자가 넘는 문장을 나누고, 짧은 문장을 합친다 | 도메인 단위 테스트: AC-4 (`.` `?` `!` `。` `…` 뒤 공백과 문단 끝, `?!`). AC-5 (닫는 따옴표와 괄호가 앞 문장에 붙음). AC-6 (`만든다.물이`). AC-7 (`1.` `12.` `가.` `a.` `Ⅰ.`). AC-8 (`3.14`, `1945. 8. 15.`). AC-9 (약어 대표 `e.g.`와 `Dr.`, 이니셜 `J.`). AC-10 (괄호 안 200자는 안 끊음, 201자는 끊음, `"` 짝, 문단 안에서 닫히지 않는 괄호는 끊음). AC-11 (90자 1문장, 91자 2문장, 200자 3문장이고 조각 길이가 비슷함). AC-12 (20자 떨어진 쉼표 뒤에서 자름, 21자 떨어진 쉼표만 있으면 가장 가까운 공백, 공백 없는 문장은 안 나눔). AC-13 (3자는 다음과 합침, 다음이 없으면 앞과 합침, 합치면 91자인 다음 대신 앞과 합침, 앞뒤 모두 91자이면 그대로, 문단에 하나뿐이면 그대로, 4자는 안 합침, 합친 글이 문단의 글 그대로) |
| 3 | `Section.splitSentences()`: 회차의 글을 문단으로 나누고, 문단마다 `SentenceSplitter`로 나눠 순번과 문단 순번을 매긴 문장을 만들고, 결과를 검사한다. `Section.verifySentences(sentences)`: R-SECTION-13, R-SECTION-14를 검사한다 | 도메인 단위 테스트: AC-2 (공백뿐인 줄을 건너뛰고 순번 1, 2, 3과 문단 순번 1, 2, 2. 문장은 문단에 걸치지 않음). AC-3 (문장의 글이 앞뒤 공백을 지운 문단의 글 조각). AC-15 (`verifySentences`가 빈 목록, 공백뿐인 문장, 회차의 글에 없는 글, 빠진 글, 순서가 바뀐 글을 `DEFAULT_INTERNAL_ERROR`로 거절하고, 사이에 공백과 줄바꿈만 남은 문장은 통과) |
| 4 | `SectionRepository.findAllByMaterialIdAndStatus`, `SentenceManager.confirm(materialId)`: 자료의 회차를 읽어 회차마다 문장을 만들고 저장한다 | 구현 계층 테스트: AC-1 (자료의 회차마다 문장이 저장되고, 문장이 그 회차를 가리키고, 순번이 1부터 이어진다. 다른 자료의 회차에는 문장을 만들지 않는다) |
| 5 | `SectionsConfirmedListener.confirmSentences(event)`: 확정 이벤트를 같은 트랜잭션에서 받아 `SentenceManager.confirm`을 부른다 | 응용 계층 통합 테스트: AC-1 (확정하면 회차 셋 모두에 문장이 있다). AC-14 (공백 없는 1,501자의 글로 확정하면 실패하고 회차와 문장이 없고 자료가 DRAFT다) |
| 6 | API 계약: spec의 `API`대로 `confirmMaterial`에 500의 설명을 더한다. `SectionControllerDocs`의 `@Operation` 설명에 500을 더한다 | `/v3/api-docs`의 경로, 요청, 응답이 `docs/api/openapi.yml`과 같다 (사람이 확인) |

- #86의 `FakeSectionsConfirmedListener`는 그대로 둔다. #86의 AC-13(받는 쪽이 실패하면 롤백)을 확인하는 데 쓴다.
- 500의 응답 모양은 전역 예외 처리기가 정하므로 표현 계층 테스트를 더하지 않는다.

## 구조
```
SectionService.confirm(memberId, confirmDraft)                 쓰기 트랜잭션 (#86 그대로)
  ...
  3. sectionManager.confirm(materialId, adjustedSections)
       sectionRepository.saveAll(sections)
       publishEvent(SectionsConfirmedEvent(materialId))
         → SectionsConfirmedListener.confirmSentences(event)    같은 트랜잭션 (@EventListener)
             sentenceManager.confirm(materialId)

SentenceManager.confirm(Long materialId)                        쓰기 트랜잭션 (@Transactional, 확정의 트랜잭션에 합류)
  1. List<Section> sections = sectionRepository.findAllByMaterialIdAndStatus(materialId, ACTIVE)
  2. 회차마다 List<Sentence> sentences = section.splitSentences()
  3. sentenceRepository.saveAll(모든 회차의 문장)
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 도메인 (`section/domain`) | `Sentence.confirm(sectionId, seq, paragraphSeq, text, clozeRanges)` | 문장을 만들고 문장의 글의 글자 수를 센다(`CharacterCount`) |
| 도메인 (`section/domain`) | `SentenceSplitter.split(String paragraph)` | 문단 하나를 문장의 글 목록으로 나눈다(LOG-603~606). 상태 없는 final 클래스 |
| 도메인 (`section/domain`) | `Section.splitSentences()` | 글의 줄마다 공백뿐인 줄을 건너뛰고 문단 순번을 매기고, `SentenceSplitter`로 나눈 글로 순번 1부터 `Sentence`를 만든 뒤 `verifySentences`로 검사한다 |
| 도메인 (`section/domain`) | `Section.verifySentences(List<Sentence>)` | R-SECTION-13, R-SECTION-14. 어기면 `CustomException(DEFAULT_INTERNAL_ERROR, "문장 결과 검사 실패 - sectionId=…")` |
| 인프라 (`section/infrastructure`) | `SectionRepository.findAllByMaterialIdAndStatus` | 자료의 회차를 읽는다 |
| 구현 (`section/implement`) | `SentenceManager.confirm(materialId)` | 자료의 회차마다 문장을 만들고 저장한다. 쓰기 트랜잭션 |
| 리스너 (`section/listener`) | `SectionsConfirmedListener.confirmSentences(SectionsConfirmedEvent)` | `@EventListener`로 확정과 같은 트랜잭션에서 받아 `SentenceManager.confirm`을 부른다 |

- 로그: `[SentenceManager] 문장 만들기 - materialId={}, sentenceCount={}`. 문장의 글은 남기지 않는다.
- 문장 나누기는 문단의 글에서 자를 자리(시작, 끝)를 정하고 마지막에 잘라, 문장의 글이 문단의 글 그대로다(LOG-608).
