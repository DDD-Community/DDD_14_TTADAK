# Plan: 운영 서버 실행 환경 구성

- 상태: 승인
- spec: `docs/spec/267-prod-server-runtime.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `server/infra/compose.yaml`을 쓴다. 공통 설정(`restart`, `stop_grace_period`, `security_opt`, `logging`)은 YAML 앵커 하나로 묶는다. env 파일은 `../../../env/<서비스>.env`로 읽는다 | [문서] AC-3 |
| 2 | 서버 기기에 `~/ddadak/env/`(700)와 env 파일 셋(600)을 만든다. `postgres.env`에는 마스터 비밀번호를 넣고, `api.env`와 `cloudflared.env`는 이름만 적는다. 값은 사람이 넣는다 | 실행으로 확인한다 (AC-7) |
| 3 | 병합 전이라 배포 폴더 대신 `~/ddadak/check-267/server/infra/`에 `compose.yaml`을 복사해 시험한다. `~/ddadak/env/`와의 상대 경로는 배포 폴더와 같다 | 없음 (시험 준비) |
| 4 | 서버 기기에서 `docker compose config`를 태그가 있을 때와 없을 때 실행한다 | 실행으로 확인한다 (AC-4) |
| 5 | `postgres`와 `nginx`를 띄우고 healthy를 본다. `alpine:3.20` 임시 컨테이너를 `ddadak_db`와 `ddadak_app`에 붙여 `wget https://www.google.com`을 부른다 | 실행으로 확인한다 (AC-5) |
| 6 | `server/infra/README.md`를 쓴다. 서버 기기 설정의 항목마다 확인 명령과 기대 결과를 적는다. 2026-12-14의 설정을 2026-12-15에 읽어 본 명령을 쓴다 | [문서] AC-9, AC-8 |
| 7 | 런북의 확인 명령을 서버 기기에서 실행하고, ARP 표를 본다. 사람에게 Tailscale 2단계 인증과 공유기 UPnP를 확인받는다 | 실행으로 확인한다 (AC-1, AC-2) |
| 8 | 사람이 서버 기기를 다시 켠다(서버 전용 사용자는 관리자가 아니다). 켜진 뒤 SSH로 컨테이너의 상태를 본다 | 실행으로 확인한다 (AC-6) |
| 9 | 시험이 끝나면 `~/ddadak/check-267/`의 컨테이너를 끄고 폴더를 지운다. 볼륨과 env 파일은 남긴다. 병합 뒤에 런북대로 배포 폴더에서 다시 띄운다 | 없음 (정리) |

실행으로 확인한 결과는 일지에 적는다. Java 코드가 없어 Gradle 테스트는 바뀌지 않는다. `./gradlew build`는 커밋 전에 돌린다.

## 구조
Java 클래스, 서비스, DTO, 트랜잭션은 없다.

```
서버 기기의 서버 전용 사용자
~/ddadak/
├── repo/                  배포 폴더 (저장소 체크아웃, #263이 SHA로 맞춤)
│   └── server/infra/
│       ├── compose.yaml
│       └── README.md      런북
└── env/                   700, 저장소 밖
    ├── api.env            600
    ├── postgres.env       600
    └── cloudflared.env    600
```

- Compose의 env 파일 경로(`../../../env/`)는 위 폴더 구조에 기댄다. 폴더 구조를 바꾸면 Compose도 함께 바꾼다.
- 볼륨은 프로젝트 이름과 무관하게 `ddadak-postgres-data`로 이름을 고정한다. 배포 폴더를 옮겨도 같은 볼륨을 쓴다.
