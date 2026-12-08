# Spec: 팀 DB 문서의 엔티티와 리포지토리 만들기

- 상태: 승인
- 관련: `docs/domain/material.md`, `docs/domain/section.md`, `docs/domain/study.md`, `docs/architecture.md`, 팀 DB 문서(2026-12-07)

## 목표
팀 DB 문서의 테이블 중 엔티티가 없는 6개(`material`, `material_content`, `section`, `sentence`, `study_record`, `sentence_record`)의 엔티티와 리포지토리를 만든다. 자료, 회차, 필사 티켓이 같은 엔티티를 따로 만들다 부딪치지 않게 한다.

## 범위
- 할 것:
  - 6개 테이블의 엔티티. 필드, 칼럼 매핑, 상태의 enum, 만드는 정적 팩토리
  - 엔티티마다 리포지토리. `JpaRepository`만 상속하고 조회 메서드를 두지 않는다
  - jsonb 칼럼 7개의 매핑. 팀 DB 문서의 예시와 같은 모양으로 저장한다
  - 유니크 제약 3개: 자료 본문의 자료 id, 문장의 (회차 id, 순번), 문장 기록의 (학습 기록 id, 문장 id)
  - domain: 자료 본문 애그리거트, 원문을 파일별 글로 바꾸기, 원본 파일의 속성, 문장 애그리거트, 학습 도메인
- 안 할 것:
  - 엔티티의 업무 행위와 불변식 검사. 정적 팩토리는 받은 값의 `null`만 막는다. 자료 이름의 길이(R-MAT-1), 원본 파일의 개수(R-MAT-2), 글자 수의 범위(R-MAT-3), 처리 상태의 변화(R-MAT-6, R-MAT-7), 회차와 키워드의 규칙(R-SECTION-1~9), 문장이 바뀌지 않는 규칙(R-SECTION-10)은 그 행위를 만드는 티켓이 테스트와 함께 넣는다. R-SECTION-10은 문장을 만드는 확정 티켓(#86)이 넣는다(2026-12-08 사용자 결정)
  - 글자 수를 세는 일(LOG-410 글자 수). 정적 팩토리는 받은 글자 수를 그대로 갖는다
  - 키워드 값 객체(`Keyword`). 이 티켓의 회차는 키워드를 문자열 목록으로 갖는다. 확정 티켓(#86)이 값 객체로 바꾼다
  - 진행 중인 판의 부분 유니크 인덱스(R-STUDY-1). JPA가 만들지 못하는 제약이다. 판을 시작하는 필사 티켓이 만드는 방법과 확인하는 방법을 정한다
  - 외래 키 제약. 애그리거트는 다른 애그리거트를 id로만 가리키고, 기존 테이블(`member_consent`, `refresh_token`)도 외래 키 제약이 없다
  - 퀴즈 테이블. 팀 DB 문서에서 보류다
  - `member`, `member_consent`, `refresh_token`을 팀 DB 문서에 맞추는 일
  - 마이그레이션 파일. 첫 배포 전에는 JPA가 스키마를 만든다(`docs/architecture.md`의 스택)
  - 지워진 행을 거르는 조회. 리포지토리에 조회 메서드가 없다
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 같은 자료의 자료 본문을 두 번 저장한다 | DB가 두 번째를 저장하지 않는다 |
| AC-2 | 한 회차에 순번이 같은 문장을 두 번 저장한다 | DB가 두 번째를 저장하지 않는다 |
| AC-3 | 한 학습 기록에 같은 문장의 문장 기록을 두 번 저장한다 | DB가 두 번째를 저장하지 않는다 |
| AC-4 | 값이 없는 키가 있는 원본 파일 목록, 원문, 세부 기록과 빈칸 위치를 저장한다 | DB의 JSON이 "데이터 변경"의 jsonb 모양과 같다. 값이 없는 키는 JSON에 없고, 빈칸 위치는 배열이다 |
| AC-5 | [문서] 6개 엔티티를 읽는다 | 만드는 정적 팩토리 말고 업무 행위 메서드가 없다 |
| AC-6 | 구조 검사를 실행한다 | 통과한다 |

칼럼의 이름, 타입, 길이, NULL 허용과 jsonb 값을 다시 읽는 일은 테스트하지 않는다. 엔티티의 매핑을 Hibernate가 그대로 옮기는 동작이다(`.claude/rules/testing.md`의 "Spring과 라이브러리의 기능", 2026-12-08 사용자 결정).

## 데이터 변경
테이블 6개를 더한다. 모든 테이블은 공통 칼럼을 갖는다.

공통 칼럼 (`BaseEntity`)
| 칼럼 | 타입 | NULL |
|---|---|---|
| id | bigint, 자동 증가, PK | 아니오 |
| created_at | timestamp | 아니오 |
| updated_at | timestamp | 아니오 |
| status | varchar(255) | 아니오 |
| deleted_at | timestamp | 예 |

팀 DB 문서와 다른 곳
- 시각은 `timestamptz`가 아니라 `timestamp`다. 코드의 시각은 `Asia/Seoul`의 `LocalDateTime`이고 기존 테이블과 같다(`.claude/rules/conventions.md`의 "현재 시각").
- `material`의 처리 상태 칼럼은 `status`가 아니라 `processing_status`다. `status`는 공통 칼럼의 삭제 상태다(`.claude/rules/conventions.md`의 "엔티티").
- 공통 칼럼에 `status`와 `deleted_at`이 있다.
- `*_id` 칼럼에 외래 키 제약이 없다.
- `study_record`에 진행 중인 판의 부분 유니크 인덱스가 없다.
- `material.char_count`와 `study_record.last_opened_seq`는 NULL을 허용하지 않고 0에서 시작한다. 값이 없는 것을 0으로 나타낸다(2026-12-08 사용자 결정).

`material`
| 칼럼 | 타입 | NULL | 값 |
|---|---|---|---|
| member_id | bigint | 아니오 | |
| title | varchar(30) | 아니오 | |
| input_type | varchar(10) | 아니오 | FILE, TEXT |
| processing_status | varchar(20) | 아니오 | EXTRACTING, SPLITTING, DRAFT, CONFIRMED, FAILED |
| failure_reason | varchar(30) | 예 | TOO_SHORT, TOO_LONG, ENCODING_FAILED, SCANNED_PDF, ENCRYPTED_PDF, EXTRACTION_FAILED, SPLIT_FAILED |
| file_infos | jsonb | 아니오 | 원본 파일 목록. 입력 방식이 TEXT면 빈 배열 |
| char_count | integer | 아니오 | 글 뽑기를 마치기 전에는 0 |
| last_studied_at | timestamp | 예 | |

`material_content`
| 칼럼 | 타입 | NULL | 값 |
|---|---|---|---|
| material_id | bigint | 아니오 | 유일 |
| content | jsonb | 아니오 | 원문 |
| ai_split | jsonb | 예 | 초안. 회차 나누기 전에는 NULL |

`section`
| 칼럼 | 타입 | NULL | 값 |
|---|---|---|---|
| material_id | bigint | 아니오 | |
| section_order | integer | 아니오 | |
| title | varchar(255) | 아니오 | |
| keywords | jsonb | 아니오 | 없으면 빈 배열 |
| content | jsonb | 아니오 | |
| char_count | integer | 아니오 | |

`sentence`
| 칼럼 | 타입 | NULL | 값 |
|---|---|---|---|
| section_id | bigint | 아니오 | (section_id, seq) 유일 |
| seq | integer | 아니오 | |
| text | varchar(1500) | 아니오 | |
| typing_text | varchar(1500) | 아니오 | |
| char_count | integer | 아니오 | |
| cloze_ranges | jsonb | 예 | 없으면 NULL |

`study_record`
| 칼럼 | 타입 | NULL | 값 |
|---|---|---|---|
| member_id | bigint | 아니오 | |
| section_id | bigint | 아니오 | |
| activity | varchar(10) | 아니오 | TRACE, CLOZE, RECALL |
| last_opened_seq | integer | 아니오 | 연 문장이 없으면 0 |
| peek_count | integer | 아니오 | 만들 때 0 |
| started_at | timestamp | 아니오 | |
| completed_at | timestamp | 예 | |
| abandoned_at | timestamp | 예 | |

`sentence_record`
| 칼럼 | 타입 | NULL | 값 |
|---|---|---|---|
| study_record_id | bigint | 아니오 | (study_record_id, sentence_id) 유일 |
| sentence_id | bigint | 아니오 | |
| duration_sec | integer | 아니오 | |
| detail | jsonb | 아니오 | |
| completed_at | timestamp | 아니오 | |

jsonb 모양

`material.file_infos`. `pageCount`는 PDF에만 있다. `type`은 PDF, DOCX, TXT, MD 중 하나다.
```json
[
  {"seq": 1, "name": "한국사_핵심정리.pdf", "type": "PDF", "pageCount": 68},
  {"seq": 2, "name": "메모.txt", "type": "TXT"}
]
```

`material_content.content`. 붙여넣은 글은 `fileSeq`가 없는 항목 하나다.
```json
[
  {"fileSeq": 1, "text": "구석기 시대 사람들은 뗀석기를 쓰며..."},
  {"fileSeq": 2, "text": "시험에 자주 나오는 내용은..."}
]
```

`material_content.ai_split`
```json
[
  {
    "title": "선사 시대부터 고조선",
    "keywords": ["빗살무늬토기", "고인돌", "8조법"],
    "text": "구석기 시대 사람들은 뗀석기를 쓰며..."
  }
]
```

`section.keywords`
```json
["빗살무늬토기", "고인돌", "8조법"]
```

`section.content`
```json
[
  {"text": "구석기 시대 사람들은 뗀석기를 쓰며 이동 생활을 하였다."}
]
```

`sentence.cloze_ranges`. 항목은 [시작 위치, 끝 위치, 고른 까닭]이다.
```json
[
  [0, 3, "핵심어"],
  [9, 16, "핵심어"]
]
```

`sentence_record.detail`. 단계마다 있는 키만 담는다.
```json
{"cellCount": 31, "firstCorrectCount": 29}
```
```json
{"cellCount": 12, "firstCorrectCount": 9, "hintLevel": 2}
```
```json
{
  "answerText": "신석기 시대에는 빗살무니 토기를 만들고 농경을 시작하였다.",
  "peeked": true,
  "acceptedWords": [2]
}
```
