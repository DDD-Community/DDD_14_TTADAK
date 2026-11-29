// 갱신 기록 페이지(changelog.md)의 날짜 묶음을 만든다.
// - changes/_archive.md: 2026-11-29까지의 기록(표). 고치지 않는다.
// - changes/YYYY-MM-DD-짧은-이름.md: 변경 하나에 파일 하나. 내용은 "바뀐 내용" 한 줄.
// 파일 이름이 PR마다 달라 여러 PR이 동시에 기록을 더해도 충돌하지 않는다.
// 디스코드 알림(.github/workflows/wiki.yml)도 새로 생긴 파일을 읽어 보낸다.
//
// 순서: 최근 날짜가 위. 같은 날 안에서는 main에 들어온 시각(git)이 늦은 기록이 위,
// 아직 커밋하지 않은 기록은 맨 위. 옛 기록(_archive.md)은 같은 날 안에서 아래 줄이 더 최근이다.
import { execFileSync } from 'node:child_process'
import fs from 'node:fs'
import path from 'node:path'
import { createMarkdownRenderer } from 'vitepress'

export interface ChangeItem {
  id: string // 줄 주소. 조각 파일은 파일 이름(2026-11-29-wiki-v2), 옛 기록은 old-줄번호
  html: string
}
export interface ChangeDay {
  id: string // d2026-11-29
  date: string // 2026-11-29(일)
  items: ChangeItem[]
}

declare const data: ChangeDay[]
export { data }

const DAYS = ['일', '월', '화', '수', '목', '금', '토']
const NAME = /^(\d{4})-(\d{2})-(\d{2})-[a-z0-9]+(?:-[a-z0-9]+)*\.md$/

// 파일이 처음 커밋된 시각(초). 커밋 전이거나 git을 못 쓰면 맨 위로 보낸다.
function addedAt(file: string): number {
  try {
    const out = execFileSync('git', ['log', '--diff-filter=A', '--format=%ct', '-1', '--', path.basename(file)], {
      cwd: path.dirname(file),
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'ignore'],
    }).trim()
    return out ? Number(out) : Infinity
  } catch {
    return Infinity
  }
}

const dayOf = (y: string, mo: string, d: string) => DAYS[new Date(Date.UTC(+y, +mo - 1, +d)).getUTCDay()]

export default {
  watch: ['./changes/*.md'],
  async load(files: string[]): Promise<ChangeDay[]> {
    if (files.length === 0) return []
    const dir = path.dirname(files[0])
    const md = await createMarkdownRenderer(dir)
    const render = (text: string) => md.renderInline(text, { relativePath: 'guide/changelog.md', cleanUrls: true })
    // rank가 클수록 같은 날 안에서 위
    const rows: { iso: string; rank: number; name: string; item: ChangeItem }[] = []

    for (const file of [...files].sort()) {
      const name = path.basename(file)
      const text = fs.readFileSync(file, 'utf8')
      if (name === '_archive.md') {
        text.split('\n').forEach((line, i) => {
          const m = line.match(/^\|\s*(\d{4}-\d{2}-\d{2})\([^)]*\)\s*\|(.*)\|\s*$/)
          if (m) rows.push({ iso: m[1], rank: -1e6 + i, name, item: { id: `old-${i + 1}`, html: render(m[2].trim()) } })
        })
        continue
      }
      const m = name.match(NAME)
      if (!m) throw new Error(`갱신 기록 파일 이름이 규칙과 다릅니다: ${name} (예: 2026-12-01-quiz-scope.md)`)
      const body = text.trim().replace(/\s*\n\s*/g, ' ')
      if (!body) throw new Error(`갱신 기록 파일이 비어 있습니다: ${name}`)
      const [, y, mo, d] = m
      rows.push({ iso: `${y}-${mo}-${d}`, rank: addedAt(file), name, item: { id: name.replace(/\.md$/, ''), html: render(body) } })
    }

    rows.sort((a, b) => (a.iso !== b.iso ? (a.iso < b.iso ? 1 : -1) : b.rank - a.rank || (a.name < b.name ? -1 : 1)))
    const days: ChangeDay[] = []
    for (const r of rows) {
      let day = days[days.length - 1]
      if (!day || day.id !== `d${r.iso}`) {
        const [y, mo, d] = r.iso.split('-')
        day = { id: `d${r.iso}`, date: `${r.iso}(${dayOf(y, mo, d)})`, items: [] }
        days.push(day)
      }
      day.items.push(r.item)
    }
    return days
  },
}
