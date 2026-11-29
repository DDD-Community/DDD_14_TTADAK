import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { defineConfig } from 'vitepress'
import { scanRules, wikiMarkdown } from './wiki/markdown'
import { writeLlms } from './wiki/llms'

const DOCS = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const BASE = '/DDD_14_TTADAK/'
const SITE = 'https://ddd-community.github.io/DDD_14_TTADAK'

// 제목 주소(#...)를 만든다. VitePress 기본 규칙과 같고, 마지막에 NFC로 되돌리는 것만 다르다.
// 기본 규칙은 NFKD로 풀어 한글이 자모로 쪼개진 주소(id)가 되어, 다른 페이지에서
// 완성형으로 건 링크가 그 제목으로 가지 못한다. 정책서·서비스 페이지는 {#s1}처럼 주소를 직접 적는다.
const slugify = (str: string) =>
  str
    .normalize('NFKD')
    .replace(/[̀-ͯ]/g, '')
    .replace(/[\u0000-\u001f]/g, '')
    .replace(/[\s~`!@#$%^&*()\-_+=[\]{}|\\;:"'“”‘’<>,.?/]+/g, '-')
    .replace(/-{2,}/g, '-')
    .replace(/^-+|-+$/g, '')
    .replace(/^(\d)/, '_$1')
    .toLowerCase()
    .normalize('NFC')

// 규칙 번호(LOG-605, TRN-14 …) → 그 규칙 줄이 있는 페이지
const rules = scanRules(DOCS)

export default defineConfig({
  lang: 'ko-KR',
  title: '따닥 위키',
  description: '따닥 기획·정책 라이브 위키 (WEB 1팀)',
  base: BASE,
  cleanUrls: true,
  // 갱신 기록 조각 파일은 페이지로 만들지 않는다. guide/changelog.data.ts가 모아서 갱신 기록 페이지에 그린다.
  srcExclude: ['guide/changes/**'],
  // 페이지 안 주소로 갈 때 위쪽 머리줄(제목 줄 + 탭 줄)에 가리지 않게 한다
  scrollOffset: { selector: '.top', padding: 24 },
  markdown: {
    anchor: { slugify },
    config(md) {
      wikiMarkdown(md, { rules, base: BASE })
    },
  },
  lastUpdated: true,
  head: [
    ['link', { rel: 'icon', href: `${BASE}favicon.svg` }],
    ['link', { rel: 'stylesheet', crossorigin: '', href: 'https://cdn.jsdelivr.net/gh/orioncactus/pretendard@v1.3.9/dist/web/variable/pretendardvariable-dynamic-subset.min.css' }],
  ],
  themeConfig: {
    // 옛 비즈니스 로직 페이지(/product/logic#log-605)로 들어오면 새 페이지로 보낸다
    rules,
    search: {
      provider: 'local',
      options: {
        translations: {
          button: { buttonText: '검색', buttonAriaLabel: '검색' },
          modal: {
            displayDetails: '자세히 보기',
            resetButtonTitle: '지우기',
            backButtonTitle: '닫기',
            noResultsText: '찾는 내용이 없어요',
            footer: { selectText: '열기', navigateText: '이동', closeText: '닫기' },
          },
        },
      },
    },
    editLink: {
      pattern: 'https://github.com/DDD-Community/DDD_14_TTADAK/edit/main/wiki/docs/:path',
      text: '이 페이지 고치기',
    },
  },
  async buildEnd(site) {
    // AI에 넘길 llms.txt(목차)와 llms-full.txt(정책서·서비스 전체 본문)
    writeLlms(DOCS, site.outDir, SITE)
  },
})
