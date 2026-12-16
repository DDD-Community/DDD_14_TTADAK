# Plan: 배포 스크립트 구성

- 상태: 승인
- spec: `docs/spec/263-deploy-script.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 시험 환경을 만든다. 임시 `HOME`에 운영과 같은 폴더(`ddadak/repo`, `ddadak/env`)를 두고 로컬에서 운영 Compose를 띄운다. `$HOME/.orbstack/bin`에 가짜 `curl`을 두어 GitHub의 답과 Discord의 요청을 흉내 낸다. 뜨는 이미지와 뜨지 않는 이미지를 `main`의 커밋 SHA로 태그한다. 저장소에 넣지 않는다 | 없음 (준비) |
| 2 | `server/infra/deploy/deploy.sh`에 손으로 하는 배포를 쓴다. 확인, 받기, 배포 폴더 맞추기, `api` 바꾸기, 헬스 체크 | 로컬에서 실행으로 확인한다 (AC-1, AC-9) |
| 3 | 되돌리기와 Discord 알림을 더한다 | 로컬에서 실행으로 확인한다 (AC-2, AC-3, AC-12) |
| 4 | `--auto`, `--pin`, `--unpin`, 되돌린 SHA의 기록, 잠금을 더한다 | 로컬에서 실행으로 확인한다 (AC-4, AC-5, AC-6, AC-7, AC-8, AC-10, AC-16). 배포가 도는 동안 하나를 더 실행해 잠금을 본다 |
| 5 | 이미지 정리를 더한다 | 로컬에서 실행으로 확인한다 (AC-11) |
| 6 | launchd 설정 `server/infra/deploy/cloud.ddadak.deploy.plist`를 쓴다. 사용자 이름은 넣지 않는다 | `plutil -lint`로 확인한다 |
| 7 | 런북을 고친다. 2단계의 "배포 스크립트(#263)가 한다"를 설치 안내로 바꾸고, "할 것"의 런북 항목을 더한다 | [문서] AC-14, AC-15 |
| 8 | 서버 기기에서 확인한다. 첫 배포가 끝난 뒤 담당자의 확인을 받고 한다. 떠 있는 이미지에 마지막 성공 빌드보다 앞선 `main`의 SHA로 태그를 하나 더 붙여 그 태그로 배포한 뒤, 마지막 성공 빌드의 이미지를 지우고 launchd를 켠다. launchd가 이미지를 다시 받아 배포하는지 본다 | 서버 기기에서 실행으로 확인한다 (AC-13) |
| 9 | 로컬의 시험 컨테이너, 볼륨, 이미지, 임시 폴더와 서버 기기의 시험 태그를 지운다. 병합 뒤에 런북대로 배포 폴더의 스크립트를 다시 설치한다 | 없음 (정리) |

실행으로 확인한 결과는 일지에 적는다. Java 코드가 없어 Gradle 테스트는 바뀌지 않는다. `./gradlew build`는 커밋 전에 돌린다.

## 구조
Java 클래스, 서비스, DTO, 트랜잭션은 없다.

```
server/infra/
├── README.md                        런북
└── deploy/
    ├── deploy.sh                    배포, 되돌리기, 고정, 알림
    └── cloud.ddadak.deploy.plist    2분마다 --auto

서버 기기  ~/.local/bin/ddadak-deploy        deploy.sh의 복사본
           ~/ddadak/env/deploy.env      600  DISCORD_WEBHOOK_URL
           ~/ddadak/deploy/             700  스크립트의 상태
           ├── pinned                        있으면 주기적인 확인이 쉰다
           ├── failed                        되돌린 SHA
           ├── pull-failed                   받지 못해 이미 알린 SHA
           └── lock                          겹친 실행을 막는다
           ~/Library/Logs/ddadak-deploy.log  배포 기록
```

배포의 흐름:

```
잠금 → SHA 확인 → nginx 확인 → 이미지 받기 ─실패→ 알림, 끝 (바뀐 것 없음)
  → 배포 폴더 맞추기, api 바꾸기 → 헬스 체크 90초 ─성공→ 기록 지우기, 이미지 정리
                                        └실패→ 배포 폴더와 api 되돌리기 → 헬스 체크 → failed 기록, 알림
```

- 스크립트는 배포 폴더 밖에 복사해 실행한다. 배포 폴더를 다른 SHA로 맞추면 실행 중인 스크립트 파일이 바뀐다. `backup.sh`와 같은 방식이다.
- 지금 떠 있는 SHA는 따로 적지 않고 `api` 컨테이너의 이미지 태그에서 읽는다. 사람이 Compose로 직접 바꿔도 맞다.
- `api`는 `docker compose up -d --no-deps api`로 바꾼다.
- 잠금은 macOS의 `lockf`다. 프로세스가 죽으면 풀려, 정전 뒤에 남은 잠금이 배포를 막지 않는다.
- launchd의 PATH에는 OrbStack의 `docker`가 없다. 스크립트가 PATH를 더한다.
- 웹훅 주소는 `curl`의 인자가 아니라 표준 입력의 설정으로 넘긴다. 인자로 넘기면 프로세스 목록에 보인다.
- 주기적인 확인은 할 일이 없으면 로그를 남기지 않는다. 2분마다 한 줄이 쌓이지 않는다.
