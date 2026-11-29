import { defineConfig } from 'vitepress'

// 제목 주소(#...)를 만든다. VitePress 기본 규칙과 같고, 마지막에 NFC로 되돌리는 것만 다르다.
// 기본 규칙은 NFKD로 풀어 한글이 자모로 쪼개진 주소(id)가 되어, 다른 페이지에서
// logic#_6-문장-나누기처럼 완성형으로 건 링크가 그 제목으로 가지 못한다.
const slugify = (str: string) =>
  str
    .normalize('NFKD')
    .replace(/[\u0300-\u036F]/g, '')
    .replace(/[\u0000-\u001f]/g, '')
    .replace(/[\s~`!@#$%^&*()\-_+=[\]{}|\\;:"'“”‘’<>,.?/]+/g, '-')
    .replace(/-{2,}/g, '-')
    .replace(/^-+|-+$/g, '')
    .replace(/^(\d)/, '_$1')
    .toLowerCase()
    .normalize('NFC')

export default defineConfig({
  lang: 'ko-KR',
  title: '따닥 위키',
  description: '따닥 기획·정책 라이브 위키 (WEB 1팀)',
  base: '/DDD_14_TTADAK/',
  cleanUrls: true,
  // 갱신 기록 조각 파일은 페이지로 만들지 않는다. guide/changelog.data.ts가 모아서 갱신 기록 페이지에 그린다.
  srcExclude: ['guide/changes/**'],
  markdown: {
    anchor: { slugify },
    // 정책 번호(예: **SEC-06**)로 시작하는 목록 줄에 고유 주소(#sec-06)를 붙인다.
    // 노션·회의록에서 .../policy/session-split#sec-06 으로 링크하면 그 줄로 이동하고 강조된다.
    config(md) {
      md.core.ruler.push('policy_anchor', (state) => {
        const tokens = state.tokens
        const seen = new Set<string>()
        for (let i = 0; i < tokens.length; i++) {
          if (tokens[i].type !== 'list_item_open') continue
          const inline = tokens.slice(i + 1, i + 4).find((t) => t.type === 'inline')
          // 맨 앞의 빈 텍스트 토큰은 건너뛴다
          const c = inline?.children?.filter((t, k) => !(k === 0 && t.type === 'text' && t.content === ''))
          if (!c || c[0]?.type !== 'strong_open' || c[1]?.type !== 'text') continue
          const code = c[1].content.trim()
          if (!/^[A-Z]{3}-\d{2,4}$/.test(code)) continue
          const id = code.toLowerCase()
          if (seen.has(id) || tokens[i].attrGet('id')) continue
          seen.add(id)
          tokens[i].attrSet('id', id)
        }
      })
    },
  },
  lastUpdated: true,
  head: [
    ['link', { rel: 'icon', href: '/DDD_14_TTADAK/favicon.svg' }],
    ['link', { rel: 'stylesheet', crossorigin: '', href: 'https://cdn.jsdelivr.net/gh/orioncactus/pretendard@v1.3.9/dist/web/variable/pretendardvariable-dynamic-subset.min.css' }],
  ],
  themeConfig: {
    nav: [
      { text: '위키 읽는 법', link: '/guide/how-to-read' },
      { text: '서비스', link: '/product/overview' },
      { text: '정책서', link: '/policy/upload' },
      { text: '화면 설계서', link: '/screens/upload' },
      { text: '결정 기록', link: '/decisions/' },
    ],
    sidebar: [
      {
        text: '시작하기',
        items: [
          { text: '위키 읽는 법', link: '/guide/how-to-read' },
          { text: '갱신 기록', link: '/guide/changelog' },
          { text: '화면 설계 기준', link: '/guide/wireframe-standard' },
        ],
      },
      {
        text: '서비스',
        items: [
          { text: '서비스 개요', link: '/product/overview' },
          { text: '문제 정의·페르소나', link: '/product/problem' },
          { text: '세부 경험 결정 원칙', link: '/product/principles' },
          { text: '전체 흐름·화면 목록', link: '/product/flow' },
          { text: '비즈니스 로직', link: '/product/logic' },
        ],
      },
      {
        text: '정책서',
        items: [
          { text: 'HOM 내 자료(홈)', link: '/policy/home' },
          { text: 'UPL 자료 업로드', link: '/policy/upload' },
          { text: 'SEC 회차 구분', link: '/policy/session-split' },
          { text: 'TRN 필사', link: '/policy/transcription' },
          { text: 'QIZ 퀴즈', link: '/policy/quiz' },
          { text: 'ACC 계정·설정', link: '/policy/account' },
        ],
      },
      {
        text: '화면 설계서',
        items: [
          { text: '0 진입·샘플 체험', link: '/screens/entry' },
          { text: '1 홈 (내 자료)', link: '/screens/home' },
          { text: '2 자료 넣기', link: '/screens/upload' },
          { text: '3 회차 구분', link: '/screens/session-split' },
          { text: '4 필사', link: '/screens/transcription' },
          { text: '5 퀴즈', link: '/screens/quiz' },
          { text: '0 계정·설정', link: '/screens/account' },
        ],
      },
      {
        text: '결정 기록',
        items: [{ text: '회의별 결정', link: '/decisions/' }],
      },
    ],
    outline: { level: [2, 3], label: '이 페이지 목차' },
    docFooter: { prev: '이전', next: '다음' },
    lastUpdated: { text: '마지막 수정' },
    search: { provider: 'local' },
    socialLinks: [{ icon: 'github', link: 'https://github.com/DDD-Community/DDD_14_TTADAK/tree/main/wiki' }],
    editLink: {
      pattern: 'https://github.com/DDD-Community/DDD_14_TTADAK/edit/main/wiki/docs/:path',
      text: '이 페이지 고치기',
    },
  },
})
