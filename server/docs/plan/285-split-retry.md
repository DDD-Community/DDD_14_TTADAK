# Plan: 회차 나누기의 실패 재시도와 첫 줄·줄바꿈 누락 수정

- 상태: 승인
- spec: `docs/spec/285-split-retry.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `SourceOpening`(도메인): 원문의 앞부분에서 AI가 빠뜨리거나 다르게 옮긴 줄을 찾아 되돌린 글을 돌려준다. 줄은 글자와 숫자만 견준다 | 도메인 단위 테스트: AC-6 (둘째, 10번째, 11번째 줄), AC-7 (예 둘), AC-8 (되돌리지 않는 줄마다 하나, 줄 맨 앞의 표시), AC-9 |
| 2 | `Draft.withOpeningRestored(sourceText)`와 `Draft.hasLostLineBreaks(sourceText)` | 도메인 단위 테스트: 첫 회차의 글만 바뀐다. 600자 이상인 줄의 경계(599·600·601자), 원문에도 있는 경우(AC-5) |
| 3 | `DraftMaker`: 요청, 고치기, 결과 검사를 한 시도로 묶고 AUTO는 최대 2번 시도한다 | 구현 계층 테스트: AC-1, AC-2 (조합마다), AC-3, AC-4 (셋), AC-5, AC-10. NONE이 결과 검사에 걸리면 원문으로 1회차를 만드는 #84의 테스트는 그대로 통과한다 |
| 4 | `SectionInstruction`: 지시문의 규칙과 예시 | 외부 연동 테스트: AC-11 |
| 5 | 같은 자료로 다시 재기. 자료, 도구, 고치기 전의 결과는 `.review/measure/`에 있다. AI 요청은 80번 안에서 한다 | AC-12 (사람이 확인) |

- 작업 5에서 지시문만으로 얼마나 나아졌는지 보려고, AI가 돌려준 글과 서버가 고친 초안을 따로 센다.
- 이미 있는 "검사에 걸리면 회차 나누기가 실패한다"(82:AC-6)의 테스트는 응답 하나만 준비한다. 둘째 요청은 준비한 응답이 없어 실패하므로 결과가 같다.

## 구조
```
SectionService.splitDraft      바뀌지 않는다. 트랜잭션 없음
  draftMaker.make(sourceText)                                   AUTO
    시도마다 (최대 2번):
      sections = sectionSplitter.split(sourceText)              실패하면 다음 시도
      draft = Draft.of(sections)
                .withOpeningRestored(sourceText)                앞부분 되돌리기
                .withShortSectionsMerged()
      draft.checkSplitOf(sourceText)                            걸리면 다음 시도
      draft.hasLostLineBreaks(sourceText)                       사라졌으면 남겨 두고 다음 시도
    통과한 초안, 없으면 남겨 둔 첫 초안, 없으면 빈 값
  draftMaker.makeRefined(splitSource)                           NONE
    요청만 최대 2번. 앞부분을 되돌리고 결과 검사에 걸리면 원문으로 1회차
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 도메인 (`section/domain`) | `SourceOpening` (새로 만듦) | 원문의 앞부분과 AI가 돌려준 글을 견줘 되돌릴 줄을 정한다 |
| 도메인 (`section/domain`) | `Draft` | 첫 회차의 글을 되돌린 초안, 줄바꿈이 사라졌는지 |
| 구현 (`section/implement`) | `DraftMaker` | 시도와 초안 고르기. 시도 번호와 이유를 로그로 남긴다. 원문과 글은 남기지 않는다 |
| 외부 연동 (`section/external`) | `SectionInstruction` | 지시문 |
