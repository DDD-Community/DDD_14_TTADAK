# Plan: 긴 문장을 나눌 때 숫자 안의 쉼표에서 자르지 않기

- 상태: 승인
- spec: `docs/spec/287-comma-in-number.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `SentenceSplitter.findCut`이 쉼표를 고를 때 숫자 안의 쉼표를 건너뛴다. 테스트는 `SentenceSplitterTest`에 더한다 | AC-1, AC-2, AC-3 |
