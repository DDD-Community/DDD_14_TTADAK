# Plan: 운영 DB의 첫 Flyway 마이그레이션 추가

- 상태: 승인
- spec: `docs/spec/268-first-flyway-migration.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `application-test.yml`에서 `flyway.enabled: false`를 지우고 `ddl-auto`를 `validate`로 바꾼다 | 마이그레이션이 없어 DB를 쓰는 테스트가 실패한다 (red) |
| 2 | `src/main/resources/db/migration/V202612151602__init.sql`을 쓴다. 빈 DB에 JPA(`ddl-auto=create`)로 만든 스키마를 `pg_dump --schema-only`로 뽑아 기준으로 삼고, 컬럼은 `id`, 업무 컬럼, 공통 컬럼의 순서로 사람이 읽기 쉽게 정리한다 | 전체 테스트가 통과한다 |
| 3 | `DatabaseCleaner`가 `flyway_schema_history`를 비우지 않게 한다 | 전체 테스트가 통과한다 |
| 4 | 임시 DB 둘에 첫 마이그레이션과 JPA로 각각 스키마를 만들고, 컬럼과 제약의 목록을 정렬해 비교한다 | 실행으로 확인한다. 차이가 없다 (AC-3) |
| 5 | 엔티티에 컬럼을 잠시 더해 저장소 테스트를 돌리고 되돌린다. 유니크 제약 일곱을 하나씩 잠시 빼서 그 제약의 테스트를 돌리고 되돌린다. 확인하는 테스트가 없는 제약이 나오면 그 테스트를 더한다 | 실행으로 확인한다. 테스트가 실패한다 (AC-4, AC-5) |
| 6 | `application-prod.yml`에 `spring.flyway.out-of-order: true`를 더한다 | `ProfileConfigTest`에서 값이 `true`다 (AC-6의 설정) |
| 7 | 로컬에서 운영 Compose의 `postgres`와 지금 코드의 `api` 이미지를 띄운다. 계정은 `infra/db/accounts.sql`로 만든다. env 파일은 저장소 밖의 임시 폴더에 둔다 | 실행으로 확인한다 (AC-1, AC-2) |
| 8 | 7의 DB에 이른 일시의 시험용 마이그레이션을 더한 이미지를 띄운다. 시험용 파일은 저장소에 넣지 않는다 | 실행으로 확인한다 (AC-6) |
| 9 | 런북의 "평소 운영"에 "운영 DB 비우기"를 쓴다. 첫 파일을 바꾼 이미지로 기동 실패를 확인한 뒤, 런북의 명령을 그대로 실행한다. 6단계의 4에서 #268을 기다린다는 문장을 지운다 | 실행으로 확인한다 (AC-7). [문서] AC-9 |
| 10 | 규칙 문서가 구현과 맞는지 다시 읽는다 | [문서] AC-8 |
| 11 | 시험 컨테이너, 볼륨, 이미지, 임시 폴더를 지운다 | 없음 (정리) |
| 12 | `application-prod.yml`에 `spring.flyway.ignore-migration-patterns: "*:future,*:missing"`를 더한다 | `ProfileConfigTest`에서 값을 확인한다. 이른 마이그레이션을 적용한 DB에 직전 버전을 띄우는 것은 실행으로 확인한다 (AC-10) |

실행으로 확인한 결과는 리뷰를 부르기 전에 일지에 적는다.

## 구조
새 Java 클래스, 서비스, DTO, 트랜잭션은 없다.

```
src/main/resources/
├── application-prod.yml                       out-of-order와 ignore-migration-patterns를 더함
└── db/migration/
    └── V202612151602__init.sql                테이블 9개
src/test/
├── resources/application-test.yml             Flyway가 만들고 Hibernate는 validate
└── java/com/ttadak/shared/DatabaseCleaner.java  Flyway의 기록 테이블은 비우지 않음
infra/README.md                                운영 DB 비우기
```

| 실행 | 스키마를 만드는 것 | Hibernate |
|---|---|---|
| 운영 (`prod`) | Flyway, `ddadak_migrator` 계정 | `validate` |
| 테스트 (`test`) | Flyway, 테스트 컨테이너의 계정 | `validate` |
| 로컬 (`local`) | JPA | `update` |

"운영 DB 비우기"의 순서는 이렇다.
1. `api`를 멈춘다.
2. `public` 스키마의 테이블을 모두 지운다. Flyway의 기록 테이블도 지운다. 스키마는 지우지 않는다. 스키마를 지우면 `ddadak_app`과 `_ro` 계정에 권한을 주는 기본 권한이 함께 사라진다.
3. 첫 파일을 고친 이미지의 태그로 `api`를 띄운다. 옛 태그로 띄우면 옛 스키마가 다시 생긴다.
