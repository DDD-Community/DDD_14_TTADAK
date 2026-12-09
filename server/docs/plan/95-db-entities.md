# Plan: 팀 DB 문서의 엔티티와 리포지토리 만들기

- 상태: 승인
- spec: `docs/spec/95-db-entities.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 자료: `Material`, `MaterialContent`, enum, jsonb record, 리포지토리 2개, Fixture | AC-1, AC-4(`file_infos`의 `pageCount`, `content`의 `fileSeq`) |
| 2 | 회차: `Section`, `Sentence`, jsonb record, 리포지토리 2개, Fixture | AC-2, AC-4(`cloze_ranges`의 배열) |
| 3 | 학습: `StudyRecord`, `SentenceRecord`, enum, jsonb record, 리포지토리 2개, Fixture | AC-3, AC-4(`detail`의 단계마다의 키) |
| 4 | 전체 검사 | AC-6 (`ArchitectureTest`), AC-5는 리뷰에서 읽어 확인 |

검증은 확인할 것이 있는 리포지토리의 `@IntegrationTest` 테스트에 둔다. Fixture는 테스트가 쓰는 엔티티에만 만든다.
- AC-1~3: 같은 값의 둘째 행을 `saveAndFlush`하면 `DataIntegrityViolationException`이 난다.
- AC-4: `JdbcTemplate`으로 칼럼을 읽어 spec의 JSON과 견준다. 값이 없는 키(`pageCount`, `fileSeq`, 다른 단계의 `detail` 키)가 없는지, 빈칸 위치가 배열인지 본다. 이 키와 모양은 record의 Jackson 어노테이션이 정한다.

## 구조
서비스와 구현 계층은 만들지 않는다. 도메인 계층과 인프라 계층만 만든다.

```
material/
├── domain/
│   ├── Material              엔티티. upload(memberId, title, inputType, sourceFiles)
│   ├── MaterialContent       엔티티. extract(materialId, content)
│   ├── InputType, ProcessingStatus, FailureReason, FileFormat   enum
│   ├── SourceFile            record (seq, name, type, pageCount)
│   ├── FileText              record (fileSeq, text)
│   └── DraftSection          record (title, keywords, text)
└── infrastructure/
    ├── MaterialRepository
    └── MaterialContentRepository

section/
├── domain/
│   ├── Section               엔티티. confirm(materialId, sectionOrder, title, keywords, content, characterCount)
│   ├── Sentence              엔티티. confirm(sectionId, seq, text, typingText, characterCount, clozeRanges)
│   ├── SectionText           record (text)
│   └── ClozeRange            record (start, end, reason). JSON 배열로 읽고 쓴다
└── infrastructure/
    ├── SectionRepository
    └── SentenceRepository

study/
├── domain/
│   ├── StudyRecord           엔티티. start(memberId, sectionId, activity, now)
│   ├── SentenceRecord        엔티티. write(studyRecordId, sentenceId, durationSec, detail, now)
│   ├── Activity              enum
│   └── SentenceRecordDetail  record (cellCount, firstCorrectCount, hintLevel, answerText, peeked, acceptedWords)
└── infrastructure/
    ├── StudyRecordRepository
    └── SentenceRecordRepository
```

- jsonb 칼럼은 `@JdbcTypeCode(SqlTypes.JSON)`으로 매핑한다. record는 값이 `null`인 키를 JSON에 쓰지 않는다.
- 정적 팩토리는 받은 값을 채우고 `requireNonNull`로 필수 값의 `null`만 막는다. 처리 상태는 `upload`에서 EXTRACTING, 원문 보기 횟수는 `start`에서 0이다.
- 테스트 Fixture는 `src/test/java/com/ttadak/{도메인}/fixture/`에 둔다.
