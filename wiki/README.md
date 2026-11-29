# 따닥 위키

따닥(DDD 14기 WEB 1팀)의 기획·정책 라이브 위키입니다. 개발과 디자인은 이 위키를 기준으로 진행합니다.

- 사이트: https://ddd-community.github.io/DDD_14_TTADAK/
- 기능마다 **정책서**(`docs/policy/`, 원본)와 **화면 설계서**(`docs/screens/`)를 둡니다. 화면 설계서는 정책 번호로 정책서와 이어집니다.

## 쓰는 법

- 페이지는 `wiki/docs/` 아래 Markdown 파일입니다.
- 정책은 `<div class="policy">` 안에 `- **UPL-01** 규칙 한 문장` 형식으로 쓰고, "확정 / 검토 중 / 미결정" 세 묶음으로 나눕니다.
- 한 번 붙인 정책 번호는 바꾸지 않습니다. 없어진 정책은 "폐기"로 표시합니다.
- 화면 설계서는 화면마다 `SCR-UPL-01` 같은 ID, 와이어프레임, "번호 | 요소 | 액션 | 상태 | 정책" 표를 둡니다.
- 글꼴은 Pretendard(CDN), 색은 무채색입니다. 서비스 메인 컬러는 `docs/.vitepress/theme/style.css`의 `--accent`, `--accent-text`, `--accent-soft` 세 값만 바꿔 넣습니다.
- 내용을 바꾸면 갱신 기록 파일을 하나 더합니다(아래 "갱신 기록 쓰는 법").

## 갱신 기록 쓰는 법

변경 하나에 파일 하나를 `docs/guide/changes/`에 더합니다. 파일 이름이 PR마다 다르므로 여러 PR이 동시에 기록을 더해도 충돌하지 않습니다.

- 파일 이름: `YYYY-MM-DD-짧은-이름.md`. 짧은 이름은 영문 소문자·숫자·`-`만 씁니다. 예: `2026-12-01-quiz-scope.md`
- 내용: 갱신 기록 표의 "바뀐 내용" 한 줄. 날짜와 요일은 파일 이름에서 만듭니다. 마크다운(`코드`, 링크)을 쓸 수 있습니다.
- 같은 날짜의 기록은 파일 이름 순서로 보입니다.
- 이 한 줄이 팀 공지입니다. `main`에 머지되면 디스코드 기획-위키 채널에 그대로 알립니다(`.github/workflows/wiki.yml`, 저장소 비밀값 `DISCORD_WIKI_WEBHOOK_URL`). PR 알림은 github-알림 채널(`DISCORD_WEBHOOK_URL`)로 따로 갑니다.
- 이름이 규칙과 다르거나 파일이 비어 있으면 빌드가 실패합니다.
- `docs/guide/changes/_archive.md`는 2026-11-29까지의 기록이라 고치지 않습니다. 갱신 기록 페이지는 `docs/guide/changelog.data.ts`가 이 파일들을 모아 그립니다.

## 로컬에서 보기

```bash
cd wiki
npm install
npm run dev
```

`wiki/`가 바뀐 채로 `main`에 머지되면 GitHub Actions(`.github/workflows/wiki.yml`)가 GitHub Pages로 배포합니다. PR에서는 빌드만 확인합니다.

## 라이선스

- 글꼴: Pretendard, SIL Open Font License 1.1 (jsDelivr CDN으로 불러옴)
