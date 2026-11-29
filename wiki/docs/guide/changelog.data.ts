// 갱신 기록 페이지(changelog.md)의 묶음을 만든다: 날짜 → 영역 → 기록(제목 + 세부 줄).
// - changes/YYYY-MM-DD-짧은-이름.md: 변경 하나에 파일 하나.
//     ---
//     area: 정책서        (AREAS 가운데 하나)
//     ---
//     제목 한 줄(해요체)
//     - 세부 줄
// - changes/_archive.md: 2026-11-29까지의 옛 기록. "## 날짜 영역" 줄로 기록을 나눈다.
// 파일 이름이 PR마다 달라 여러 PR이 동시에 기록을 더해도 충돌하지 않는다.
// 디스코드 알림(.github/workflows/wiki.yml)도 새로 생긴 파일을 읽어 보낸다.
//
// 순서: 최근 날짜가 위. 날짜 안에서는 AREAS 순서, 영역 안에서는 main에 늦게 들어온 기록이 위(git),
// 아직 커밋하지 않은 기록은 맨 위. 옛 기록은 같은 날 안에서 아래에 적힌 기록이 더 최근이다.
import { execFileSync } from 'node:child_process'
import fs from 'node:fs'
import path from 'node:path'
import { createMarkdownRenderer } from 'vitepress'

const AREAS = ['정책서', '화면 설계서', '서비스', '결정 기록', '위키'] as const

export interface ChangeItem {
  id: string // 줄 주소. 조각 파일은 파일 이름(2026-11-29-wiki-v2), 옛 기록은 old-순번
  title: string // HTML
  details: string[] // HTML
}
export interface ChangeArea {
  name: string
  items: ChangeItem[]
}
export interface ChangeDay {
  id: string // d2026-11-29
  date: string // 2026-11-29(일)
  count: number
  areas: ChangeArea[]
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

// 제목 한 줄 + "- " 세부 줄. 세부 줄이 길어 다음 줄로 이어 쓴 것은 앞 줄에 붙인다.
function parseBody(body: string, where: string): { title: string; details: string[] } {
  const lines = body.split('\n').map((l) => l.trim()).filter(Boolean)
  const [title, ...rest] = lines
  if (!title || title.startsWith('- ')) throw new Error(`갱신 기록의 첫 줄은 제목이어야 합니다: ${where}`)
  const details: string[] = []
  for (const l of rest) {
    if (l.startsWith('- ')) details.push(l.slice(2).trim())
    else if (details.length) details[details.length - 1] += ' ' + l
    else throw new Error(`제목은 한 줄로, 세부는 "- "로 시작해 주세요: ${where}`)
  }
  return { title, details }
}

function checkArea(area: string | undefined, where: string): string {
  if (!area || !(AREAS as readonly string[]).includes(area))
    throw new Error(`갱신 기록의 area는 ${AREAS.join('·')} 가운데 하나여야 합니다: ${where} (지금: ${area ?? '없음'})`)
  return area
}

const dayOf = (iso: string) => {
  const [y, mo, d] = iso.split('-').map(Number)
  return DAYS[new Date(Date.UTC(y, mo - 1, d)).getUTCDay()]
}

export default {
  watch: ['./changes/*.md'],
  async load(files: string[]): Promise<ChangeDay[]> {
    if (files.length === 0) return []
    const md = await createMarkdownRenderer(path.dirname(files[0]))
    const render = (text: string) => md.renderInline(text, { relativePath: 'guide/changelog.md', cleanUrls: true })
    // rank가 클수록 같은 영역 안에서 위
    const rows: { iso: string; area: string; rank: number; id: string; title: string; details: string[] }[] = []

    for (const file of [...files].sort()) {
      const name = path.basename(file)
      const text = fs.readFileSync(file, 'utf8')
      if (name === '_archive.md') {
        const parts = text.split(/^## (\d{4}-\d{2}-\d{2}) +(.+)$/m)
        for (let i = 1, n = 1; i < parts.length; i += 3, n++) {
          const where = `${name} ${parts[i]} ${parts[i + 1]}`
          rows.push({ iso: parts[i], area: checkArea(parts[i + 1].trim(), where), rank: -1e6 + n, id: `old-${n}`, ...parseBody(parts[i + 2], where) })
        }
        continue
      }
      const m = name.match(NAME)
      if (!m) throw new Error(`갱신 기록 파일 이름이 규칙과 다릅니다: ${name} (예: 2026-12-01-quiz-scope.md)`)
      const fm = text.match(/^---\n([\s\S]*?)\n---\n?/)
      if (!fm) throw new Error(`갱신 기록 맨 위에 area 머리말(---)이 없습니다: ${name}`)
      const area = checkArea(fm[1].match(/^area:\s*(.+?)\s*$/m)?.[1], name)
      rows.push({ iso: `${m[1]}-${m[2]}-${m[3]}`, area, rank: addedAt(file), id: name.replace(/\.md$/, ''), ...parseBody(text.slice(fm[0].length), name) })
    }

    const ai = (a: string) => (AREAS as readonly string[]).indexOf(a)
    rows.sort((a, b) => (a.iso !== b.iso ? (a.iso < b.iso ? 1 : -1) : ai(a.area) - ai(b.area) || b.rank - a.rank || (a.id < b.id ? -1 : 1)))

    const days: ChangeDay[] = []
    for (const r of rows) {
      let day = days[days.length - 1]
      if (!day || day.id !== `d${r.iso}`) days.push((day = { id: `d${r.iso}`, date: `${r.iso}(${dayOf(r.iso)})`, count: 0, areas: [] }))
      let area = day.areas[day.areas.length - 1]
      if (!area || area.name !== r.area) day.areas.push((area = { name: r.area, items: [] }))
      area.items.push({ id: r.id, title: render(r.title), details: r.details.map(render) })
      day.count++
    }
    return days
  },
}
