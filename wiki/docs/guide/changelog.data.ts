// 갱신 기록 페이지(changelog.md)의 줄을 만든다.
// - changes/_archive.md: 2026-11-29까지의 기록(표). 고치지 않는다.
// - changes/YYYY-MM-DD-짧은-이름.md: 변경 하나에 파일 하나. 내용은 "바뀐 내용" 한 줄.
// 파일 이름이 PR마다 달라 여러 PR이 동시에 기록을 더해도 충돌하지 않는다.
// 디스코드 알림(.github/workflows/wiki.yml)도 새로 생긴 파일을 읽어 보낸다.
import fs from 'node:fs'
import path from 'node:path'
import { createMarkdownRenderer } from 'vitepress'

export interface ChangeRow {
  key: string
  date: string // 2026-11-29(일)
  html: string
}

declare const data: ChangeRow[]
export { data }

const DAYS = ['일', '월', '화', '수', '목', '금', '토']
const NAME = /^(\d{4})-(\d{2})-(\d{2})-[a-z0-9]+(?:-[a-z0-9]+)*\.md$/

export default {
  watch: ['./changes/*.md'],
  async load(files: string[]): Promise<ChangeRow[]> {
    if (files.length === 0) return []
    const dir = path.dirname(files[0])
    const md = await createMarkdownRenderer(dir)
    const render = (text: string) => md.renderInline(text, { relativePath: 'guide/changelog.md', cleanUrls: true })
    const rows: (ChangeRow & { sort: string })[] = []

    for (const file of [...files].sort()) {
      const name = path.basename(file)
      const text = fs.readFileSync(file, 'utf8')
      if (name === '_archive.md') {
        text.split('\n').forEach((line, i) => {
          const m = line.match(/^\|\s*((\d{4}-\d{2}-\d{2})\([^)]*\))\s*\|(.*)\|\s*$/)
          if (m) rows.push({ key: `archive-${i}`, sort: `${m[2]} 0 ${String(i).padStart(4, '0')}`, date: m[1], html: render(m[3].trim()) })
        })
        continue
      }
      const m = name.match(NAME)
      if (!m) throw new Error(`갱신 기록 파일 이름이 규칙과 다릅니다: ${name} (예: 2026-12-01-quiz-scope.md)`)
      const body = text.trim().replace(/\s*\n\s*/g, ' ')
      if (!body) throw new Error(`갱신 기록 파일이 비어 있습니다: ${name}`)
      const [, y, mo, d] = m
      const day = DAYS[new Date(Date.UTC(+y, +mo - 1, +d)).getUTCDay()]
      rows.push({ key: name, sort: `${y}-${mo}-${d} 1 ${name}`, date: `${y}-${mo}-${d}(${day})`, html: render(body) })
    }

    rows.sort((a, b) => (a.sort < b.sort ? -1 : a.sort > b.sort ? 1 : 0))
    return rows.map(({ sort, ...row }) => row)
  },
}
