# Spec: 운영 DB의 첫 Flyway 마이그레이션 추가

- 상태: 승인
- 관련: 티켓 #268, 에픽 #212, ADR-0016(운영 환경과 배포)의 "DB", `.claude/rules/conventions.md`의 "마이그레이션", `.claude/rules/testing.md`의 "테스트 DB"

## 목표
빈 DB에 운영 프로필로 서버를 띄우면 Flyway가 테이블을 만들고 서버가 뜬다. 테스트도 같은 마이그레이션으로 만든 DB에서 돌아, 엔티티만 바꾸고 마이그레이션을 빠뜨린 변경이 병합 전에 드러난다.

## 범위
- 할 것:
  - 지금 엔티티의 테이블 9개를 만드는 첫 마이그레이션 파일
  - 운영의 Flyway가 이미 적용한 버전보다 이른 일시의 마이그레이션도 적용하게 하는 설정(`out-of-order`)
  - 새 이미지가 적용한 마이그레이션의 파일이 없는 직전 이미지도 뜨게 하는 설정(`ignore-migration-patterns`, 2026-12-15 사용자 결정)
  - DB를 쓰는 모든 테스트를 Flyway가 만든 스키마로 바꾼다(2026-12-15 사용자 결정)
  - 마이그레이션 규칙을 `.claude/rules/conventions.md`, `.claude/rules/testing.md`, `docs/architecture.md`, ADR-0016에 적는다
  - 런북(`server/infra/README.md`)에 UT 전까지 쓰는 "운영 DB 비우기" 절차를 더하고, `api`가 첫 마이그레이션(#268)을 기다린다는 문장을 지운다
- 안 할 것:
  - 로컬 실행(`bootRun`)의 스키마. 지금처럼 JPA가 만든다(`ddl-auto: update`)
  - 엔티티에 없는 인덱스와 외래 키. 조회가 느려지는 때는 정하지 않았다
  - `NOT NULL`, 길이, CHECK 제약이 엔티티와 다른 것을 찾는 자동 검사. 첫 파일은 AC-3으로 한 번 확인하고, 그 뒤의 변경은 리뷰로 본다(2026-12-15 사용자 결정)
  - 운영 DB를 자동으로 비우는 것. 첫 파일을 고친 이미지는 DB를 비우기 전까지 뜨지 않는다. 사람이 런북대로 비운다
- 먼저 필요: #245, #261, #262, #267 (모두 병합됨)

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 빈 DB에 운영 프로필의 이미지를 띄운다 | Flyway가 테이블 9개를 만들고, 엔티티의 검증을 통과해 `GET /actuator/health`가 `UP`이다 |
| AC-2 | AC-1의 DB에서 테이블의 주인과 접속 기록을 본다 | 테이블의 주인은 `ddadak_migrator`이고, 앱의 연결 풀은 `ddadak_app`으로 접속한다 |
| AC-3 | 첫 마이그레이션으로 만든 DB와 지금 엔티티로 JPA가 만든 DB를 비교한다 | 컬럼의 이름, 타입, 길이, NULL 허용, 자동 증가와, 제약의 이름과 내용이 같다 |
| AC-4 | 엔티티에 컬럼을 더하고 마이그레이션에는 더하지 않은 채 DB를 쓰는 테스트를 실행한다 | 테스트가 실패한다 |
| AC-5 | 마이그레이션에서 유니크 제약 하나를 빼고 그 제약의 저장소 테스트를 실행한다 | 테스트가 실패한다 |
| AC-6 | 이미 적용한 버전보다 이른 일시의 마이그레이션이 든 이미지를 운영 프로필로 띄운다 | Flyway가 그 마이그레이션을 적용하고 서버가 뜬다 |
| AC-7 | 첫 파일의 내용을 바꾼 이미지를 AC-1의 DB에 띄운다 | 서버가 뜨지 않는다. 런북의 "운영 DB 비우기"를 한 뒤 다시 띄우면 `UP`이고, `ddadak_app`과 `_ro` 계정의 권한이 비우기 전과 같다 |
| AC-8 | [문서] 마이그레이션 규칙을 적은 문서 | 첫 파일을 고치는 기한이 UT(2026-12-19) 시작 전이고, 그 뒤에는 적용한 파일을 고치지 못한다고 적혀 있다. 엔티티의 테이블 매핑을 바꾸면 마이그레이션을 함께 넣는다고 적혀 있다 |
| AC-9 | [문서] `server/infra/README.md` | "운영 DB 비우기"에 쓰는 기한, 명령, 확인 명령과 기대 결과가 있다. `api`가 #268을 기다린다는 문장이 없다 |
| AC-10 | AC-6의 DB에 이른 일시의 마이그레이션이 없는 직전 이미지를 운영 프로필로 띄운다 | 서버가 뜬다. 적용한 파일의 내용이 다른 이미지는 여전히 뜨지 않는다 |

병합한 뒤 담당자가 아래 둘을 확인하고 일지에 적는다. 이미지는 `main`에 병합한 뒤에 만들어져, PR에서는 확인하지 못한다.
- 서버 기기에서 런북 6단계대로 `api`를 띄우면 `/actuator/health`가 `UP`이다(#261에서 맡김).
- 런북 7단계 뒤 인터넷에서 `https://api.ddadak.cloud/actuator/health`가 `UP`이다(#262에서 맡김).

## API
없음.

## 데이터 변경
마이그레이션 버전은 `202612151602`이고, 파일은 `V202612151602__init.sql`이다. 테이블 9개를 만든다: `member`, `consent`, `refresh_token`, `material`, `material_content`, `section`, `sentence`, `study_record`, `sentence_record`. 컬럼과 제약은 지금 엔티티로 JPA가 만드는 것과 같다.

- 유니크 제약은 일곱이다.

| 테이블 | 유일한 컬럼 |
|---|---|
| `member` | (`social_provider`, `social_id`) |
| `refresh_token` | `member_id` |
| `refresh_token` | `token_hash` |
| `material_content` | `material_id` |
| `sentence` | (`section_id`, `seq`) |
| `study_record` | (`member_id`, `section_id`, `activity`, `in_progress`) |
| `sentence_record` | (`study_record_id`, `sentence_id`) |

- enum으로 저장하는 컬럼에는 값의 목록을 확인하는 CHECK 제약이 있다. enum에 값을 더하려면 마이그레이션으로 이 제약을 바꿔야 한다.
- 외래 키는 없다.

## 정해야 할 것
없음.
