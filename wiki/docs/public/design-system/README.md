# 따닥 디자인 시스템 사이트

위키(VitePress)와 따로 된 정적 사이트예요. 빌드 없이 `index.html`이 React·Babel(CDN)로 `data/` → `lib/` → `content/` → `components/` → `layout/` → `app.jsx` 순서로 불러요.

- 주소: `/DDD_14_TTADAK/design-system/#<page-id>` (섹션은 `#<page-id>--<section-id>`)
- 값 고치기: `data/tokens.js`(Figma 값), `data/statuses.js`(정할 항목 DS-01–10), `data/pages.js`(페이지 정보·상태)
- 화면별 작업 현황: `data/screens.js`의 `TDS.screenWork`(확인 전 · 작업 중 · 완료 · 해당 없음, 메모, 날짜)
- 로드맵: `content/pages/progress-board.jsx`의 `ROADMAP`(앞으로 할 일만)과 `ORIGIN`(출발점 초안)
- 시작 전 페이지: `data/pages.js`에 `disabled: true`를 주면 사이드바에 회색으로만 보여요
- 아이콘 그림: `assets/icons/`는 `client/src/shared/assets/icon-*.svg`를 복사한 것이에요. 코드 쪽이 바뀌면 같이 복사해요
- 메뉴: `data/navigation.js` · 본문: `content/pages/*.jsx` · 틀: `styles/`, `layout/`, `components/`
- 미리 보기: `cd wiki && npm run build && npx vitepress preview docs` 뒤 `/DDD_14_TTADAK/design-system/` 열기
- 값의 기준은 Figma예요. 자세한 규칙은 사이트의 Resources › Contributing에 있어요.
