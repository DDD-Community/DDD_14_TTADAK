# 따닥 디자인 시스템 사이트

위키(VitePress)와 따로 된 정적 사이트예요. 빌드 없이 `index.html`이 React·Babel(CDN)로 `data/` → `lib/` → `content/` → `components/` → `layout/` → `app.jsx` 순서로 불러요.

- 주소: `/DDD_14_TTADAK/design-system/#<page-id>` (섹션은 `#<page-id>--<section-id>`)
- 값 고치기: `data/tokens.js`(Figma 값), `data/statuses.js`(정할 항목 DS-01–10), `data/pages.js`(페이지 정보·상태)
- 메뉴: `data/navigation.js` · 본문: `content/pages/*.jsx` · 틀: `styles/`, `layout/`, `components/`
- 미리 보기: `cd wiki && npm run build && npx vitepress preview docs` 뒤 `/DDD_14_TTADAK/design-system/` 열기
- 값의 기준은 Figma예요. 자세한 규칙은 사이트의 Resources › Contributing에 있어요.
