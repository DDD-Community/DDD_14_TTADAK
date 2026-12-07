# Spec: 텍스트 파일을 올려 원문 뽑기

- 상태: 승인
- 관련: `docs/domain/material.md`, `docs/api/openapi.yml`, UPL 자료 넣기, LOG 받는 파일, LOG 글 뽑기·정리

## 목표
txt 파일을 업로드하면 비동기로 인코딩을 판별하고 텍스트를 뽑아 정리한 뒤, 문단과 제목을 인식한다. 추출이 끝나면 상태를 SPLITTING으로 바꾼다. 추출 결과 문단은 DB에 저장하지 않는다. 나누기 티켓이 파이프라인을 연결할 때 추출 → (AI 요약) → 회차 생성을 한 흐름으로 만든다.

## 범위
- 할 것:
  - 파일 업로드 API(형식·용량·개수·시그니처 검증, 비동기 추출)
  - 자료 조회 API(처리 상태 폴링)
  - 자료 이름 자동 생성(LOG-107 자료 이름)
  - 자료 처리 상태(EXTRACTING → SPLITTING / FAILED)
  - txt 인코딩 판별(BOM → UTF-8 → CP949, LOG-202 인코딩)
  - 텍스트 정리(NFC, 줄바꿈·공백 통일, 부호 앞 공백, LOG-301·303 정리)
  - 줄 하나를 문단 하나로, 목록 인식, 긴 문단 나누기, 빈 문단 제거(LOG-401·402·407·408 문단)
  - 제목 인식(번호 꼴, 약한 제목, LOG-404·406 제목)
  - 분량 검증(LOG-411 분량)
  - 추출 실패 재시도(서버 오류 1회, LOG-208 실패)
  - 뽑기 실행기의 한도(스레드 2개, 대기열 10개, 2026-12-07 사용자 결정)와 한도를 넘은 업로드의 거절
  - 멈춘 뽑기의 정리(올린 지 3분이 지난 EXTRACTING 자료를 FAILED로, LOG-208 실패)
  - 자료를 함께 고친 두 트랜잭션 중 나중에 커밋하는 쪽의 거절(낙관적 잠금, 2026-12-07 사용자 결정)
  - Material 엔티티와 테이블(DB v6 기준)
- 안 할 것:
  - md, docx, PDF 추출(#54~56). 이번 티켓은 txt만 받는다
  - 텍스트 붙여넣기(#57)
  - 회차 나누기(SPLITTING → DRAFT). 나누기 티켓이 한다
  - 추출 결과 문단의 DB 저장. 나누기 티켓이 파이프라인을 연결할 때 메모리에서 처리한다
  - 올린 원본 파일의 보관(UPL-16 미결정)
  - 같은 이름·크기의 파일 중복 제거. 클라이언트가 처리한다(LOG-103 파일 개수)
  - 파일 하나의 타임아웃(60초, LOG-208 실패). 실행 중인 뽑기를 끊을 수 없다. 전체 3분의 정리가 대신한다
  - 코드 문단 처리. txt에서는 코드 블록이 없다. md 추출(#54)이 정한다
  - 줄을 이어 문단 만들기(LOG-401 문단의 txt 고정 폭 판별, 한글 줄 잇기). PDF 뷰어에서 복사해 txt로 올리는 경우가 드물다. 줄 잇기는 PDF 추출(#56)이 한다
  - 업로드 요청의 `splitMethod`. 회차 나누기 티켓이 받는다
  - 동시에 같은 자료를 올리는 경우. 처리하지 않는다
- 먼저 필요: #52(도메인 설계, PR #59 기준)

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | txt 파일 1개를 올린다 | 자료가 EXTRACTING 상태로 즉시 돌아오고, 비동기 추출이 끝나면 SPLITTING이 된다 |
| AC-2 | txt 파일 여러 개를 올린다 | 파일 이름의 자연 정렬 순서로 하나의 자료로 합쳐진다(LOG-104 파일 순서) |
| AC-3 | txt가 아닌 파일을 올린다 | `MATERIAL_INVALID_FILE_TYPE`으로 거절된다 |
| AC-4 | 파일 하나 또는 합계가 20MB를 넘거나, 0바이트 파일이다 | 각각 `MATERIAL_FILE_TOO_LARGE`, `MATERIAL_EMPTY_FILE`로 거절된다(LOG-102 용량) |
| AC-5 | 파일을 11개 이상 올린다 | `MATERIAL_TOO_MANY_FILES`로 거절된다(LOG-103 파일 개수) |
| AC-6 | txt의 앞 8KB에 0x00이 있다 | `MATERIAL_INVALID_SIGNATURE`로 거절된다(LOG-106 시그니처) |
| AC-7 | txt의 인코딩을 BOM → UTF-8 → CP949 순으로 판별한다 | 맞는 인코딩으로 읽힌다. 모두 실패하면 FAILED가 되고 사유가 남는다(LOG-202 인코딩). BOM은 UTF-8 BOM만 본다. UTF-16 파일은 AC-6의 0x00 검사에서 거절된다(2026-12-07 사용자 결정) |
| AC-8 | 텍스트를 정리한다 | NFC 정규화, 줄바꿈 `\n` 통일, 탭·전각 공백→공백, 전각 영숫자→반각, 제로폭·제어 문자 제거, 줄 앞뒤 공백 제거, 이어진 공백 하나로, 닫는 부호 앞·여는 부호 뒤 공백 제거(LOG-301·303 정리) |
| AC-9 | txt의 줄 | 줄 하나가 문단 하나다(LOG-401 문단) |
| AC-10 | 일정한 폭에서 줄을 바꾼 txt(PDF에서 복사한 글) | 줄을 잇지 않는다. 줄 하나가 문단 하나다 |
| AC-11 | 글머리 기호(`-` `•` `○` 등)·번호(`1.` `①` `가.` 등)로 시작하는 문단 | 목록으로 인식된다. 글머리 기호는 제거되고 번호는 남는다(LOG-402 목록) |
| AC-12 | 1,500자를 넘는 문단 | 문장 끝에서 비슷한 길이로 나뉜다(LOG-408 긴 문단) |
| AC-13 | 한글·영문·숫자·한자가 없는 문단 | 제거된다(LOG-407 빈 문단) |
| AC-14 | 번호 꼴(LOG-404 번호 꼴 제목의 표)로 시작하고, 30자 이하이고, 끝 부호로 끝나지 않는 한 줄 문단 | 제목이다. 바로 앞이나 뒤 문단이 같은 꼴이면 제목이 아니다(LOG-404 번호 꼴 제목) |
| AC-15 | 위 방법으로 제목을 하나도 못 찾은 파일 | 20자 이하, 끝 부호 없음, 다음 문단이 40자 넘는 본문이면 3단계 제목이다(LOG-406 약한 제목) |
| AC-16 | 자료 이름 | 서버가 자동 생성한다. 1개: 확장자 뺀 파일 이름. 여러 개: "첫 파일 이름 외 n개". 확장자를 빼면 이름이 비는 파일(예: `.txt`)은 파일 이름 전체를 쓴다(2026-12-07 사용자 결정). 30자를 넘으면 30자에서 자른다(LOG-107 자료 이름) |
| AC-17 | 정리한 글이 30자 미만이거나 100,000자를 넘는다 | FAILED가 되고 각각 `TOO_SHORT`, `TOO_LONG` 사유가 남는다(R-MAT-3, LOG-411 분량) |
| AC-18 | 추출 중 서버 오류가 난다 | 1회 재시도한다. 또 실패하면 FAILED가 되고 `EXTRACTION_FAILED` 사유가 남는다. 인코딩을 판별하지 못하면 재시도 없이 바로 FAILED가 되고 `ENCODING_FAILED` 사유가 남는다(LOG-208 실패) |
| AC-19 | EXTRACTING 상태의 자료를 조회한다 | 처리 상태가 EXTRACTING이다 |
| AC-20 | SPLITTING 상태의 자료를 조회한다 | 처리 상태가 SPLITTING이고 글자 수가 채워져 있다 |
| AC-21 | FAILED 상태의 자료를 조회한다 | 처리 상태가 FAILED이고 실패 사유가 포함된다 |
| AC-22 | 뽑기 실행기의 스레드 2개와 대기열 10개가 모두 차 있을 때 파일을 올린다 | `MATERIAL_UPLOAD_BUSY`(503)로 거절된다. 저장된 자료는 FAILED가 되고 `EXTRACTION_FAILED` 사유가 남는다 |
| AC-23 | 1분마다 멈춘 뽑기를 정리한다 | 올린 지 3분이 지난 EXTRACTING 자료는 FAILED가 되고 `EXTRACTION_FAILED` 사유가 남는다. 정확히 3분인 자료는 그대로다(LOG-208 실패) |
| AC-24 | FAILED가 된 자료의 뽑기가 늦게 끝난다 | 처리 상태와 실패 사유가 바뀌지 않는다 |
| AC-25 | 멈춘 뽑기 정리와 뽑기 마침이 같은 EXTRACTING 자료를 함께 고친다 | 먼저 커밋한 쪽의 결과가 남는다. 나중에 커밋하는 쪽은 거절되어 처리 상태, 실패 사유, 글자 수를 바꾸지 않는다(R-MAT-6) |

## API
API 계약은 `docs/api/openapi.yml`의 `POST /materials`와 `GET /materials/{materialId}`를 따른다. 이 티켓에서는:

- 업로드 요청의 `inputType`은 `FILE`만 받는다
- 조회 응답의 `sessions`는 빈 배열이다(나누기 전)
- 조회 응답의 `progress`와 `totalPages`는 null이다(학습 전, txt)
- 서버는 업로드 요청의 `inputType`이 `TEXT`이면 **반드시** 400 `DEFAULT_VALIDATION_FAILED`와 `inputType` 필드로 거절해야 한다. 글 붙여넣기 티켓(#57)이 이 거절을 푼다(2026-12-07 사용자 결정)
- 서버는 multipart 폼 값(`title`, `inputType`)의 검증 실패를 **반드시** JSON 본문과 같이 400 `DEFAULT_VALIDATION_FAILED`와 필드 이름으로 응답해야 한다(2026-12-07 사용자 결정)
- 서버의 업로드 한도는 파일 하나 20MB, 요청 하나 25MB다(LOG-102 용량, 요청 한도는 폼 값의 여유로 5MB를 더함, 2026-12-07 사용자 결정). 서버는 한도를 넘은 요청을 **반드시** 400 `MATERIAL_FILE_TOO_LARGE`로 거절해야 한다

이 티켓이 계약에서 바꾼 것: 업로드 요청의 `title`을 선택으로, 업로드의 400에 `MATERIAL_EMPTY_FILE`·`MATERIAL_INVALID_SIGNATURE`·`DEFAULT_VALIDATION_FAILED` 추가, 업로드의 503 `MATERIAL_UPLOAD_BUSY` 추가, 조회 응답에 `failureReason` 추가, 조회의 404를 `DEFAULT_NOT_FOUND`로(403 삭제).

오류 코드:

| 코드 | 상태 | 뜻 |
|---|---|---|
| MATERIAL_INVALID_FILE_TYPE | 400 | 지원하지 않는 파일 형식 |
| MATERIAL_FILE_TOO_LARGE | 400 | 파일 하나 또는 합계 20MB 초과 |
| MATERIAL_EMPTY_FILE | 400 | 0바이트 파일 |
| MATERIAL_TOO_MANY_FILES | 400 | 10개 초과 |
| MATERIAL_INVALID_SIGNATURE | 400 | 파일 내용이 확장자와 맞지 않음 |
| MATERIAL_UPLOAD_BUSY | 503 | 뽑기 실행기가 가득 참. 메시지: "지금 올린 자료가 많아요. 잠시 뒤 다시 올려 주세요." |

## 데이터 변경
첫 배포 전이므로 JPA가 스키마를 만든다. 마이그레이션 파일은 없다.

### material (DB v6 기준)
| 컬럼 | 타입 | 제약 |
|---|---|---|
| id | BIGINT | PK, 자동 생성 |
| member_id | BIGINT | NOT NULL |
| title | VARCHAR(30) | NOT NULL. DB v6의 VARCHAR(50)을 자료 이름 규칙(1~30자, LOG-107, 12/04 디자인 확인)에 맞췄다(2026-12-07 사용자 결정) |
| input_type | VARCHAR(10) | NOT NULL |
| processing_status | VARCHAR(20) | NOT NULL. 처리 상태. DB v6의 `status`는 BaseEntity의 삭제 상태 `status`와 겹쳐 이름을 바꿨다(2026-12-07 사용자 결정) |
| split_method | VARCHAR(10) | NULL |
| source_files | JSONB | NULL, `[{seq, name, type, bytes}]` |
| char_count | INTEGER | NOT NULL, 기본 0 |
| version | BIGINT | NOT NULL. 낙관적 잠금. DB v6에 없다(2026-12-07 사용자 결정) |
| failure_reason | VARCHAR(50) | NULL, `TOO_SHORT`·`TOO_LONG`·`ENCODING_FAILED`·`EXTRACTION_FAILED` |
| last_studied_at | TIMESTAMPTZ | NULL |
| status (BaseEntity) | VARCHAR(20) | NOT NULL, 기본 ACTIVE |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |
| deleted_at | TIMESTAMPTZ | NULL |

source_file, paragraph 별도 테이블은 없다.

## 검토 중 정책
| 번호와 이름 | 이 spec이 따르는 내용 |
|---|---|
| UPL-05 형식·용량 검사 | 서버에서 형식·용량·개수를 검사한다 |
| UPL-08 추출 실패 재시도 | 서버 오류 1회 재시도, 파일 문제는 바로 FAILED |
| LOG-208 실패 | 전체 3분을 넘은 뽑기는 FAILED(`EXTRACTION_FAILED`). 파일 하나의 60초는 두지 않는다 |
| UPL-10 여러 파일 | 최대 10개, 합계 20MB, 하나의 자료로 묶음 |
| UPL-11 자료 이름 | 서버가 파일 이름 기반으로 자동 생성, 최대 30자 |
| UPL-15 분량 | 정리한 글 30~100,000자 |
| LOG-101 형식 판별 | 확장자로 판별. 이번 티켓은 txt만 허용 |
| LOG-102 용량 | 파일·합계 20MB, 0바이트 거절 |
| LOG-103 파일 개수 | 한 자료에 10개 |
| LOG-104 파일 순서 | 파일 이름의 자연 정렬 |
| LOG-106 시그니처 | txt: 앞 8KB에 0x00 없음 |
| LOG-107 자료 이름 | 1개: 파일명, 여러 개: "첫 파일 외 n개", 30자. 확장자를 빼면 비는 파일은 파일 이름 전체 |
| LOG-202 인코딩 | UTF-8 BOM → UTF-8 → CP949. UTF-16은 받지 않는다 |
| LOG-301 문자 정리 | NFC, 줄바꿈 `\n`, 탭·전각 공백→공백, 전각 영숫자→반각, 제로폭·제어 문자 제거 |
| LOG-303 공백 정리 | 줄 앞뒤 공백, 이어진 공백, 닫는 부호 앞·여는 부호 뒤 공백 제거 |
| LOG-401 문단 | txt는 줄 하나가 문단 하나다. 기획과 다르게 고정 폭 판별과 한글 줄 잇기를 하지 않는다 |
| LOG-402 목록 | 글머리 기호·번호 인식 |
| LOG-404 번호 꼴 제목 | 번호 패턴, 30자 이하, 끝 부호 없음, 연속 같은 꼴 제외 |
| LOG-406 약한 제목 | 제목 없는 파일에서 20자 이하, 끝 부호 없음, 다음 40자 초과 |
| LOG-407 빈 문단 | 한글·영문·숫자·한자 없는 문단 제거 |
| LOG-408 긴 문단 | 1,500자 초과 시 문장 끝에서 나눔 |
| LOG-410 글자 수 | NFC 문자 하나 = 한 글자, 공백 세고 줄바꿈 안 셈 |
| LOG-411 분량 | 30~100,000자 |

## 정해야 할 것
없음.
