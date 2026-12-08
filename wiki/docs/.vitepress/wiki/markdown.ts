// 위키 Markdown 문법. wiki/README.md "글 쓰는 법"에 쓰는 법이 있다.
//
// - 규칙 줄:     `- **LOG-605** 내용`  → 그 줄에 주소(#log-605)를 붙이고 번호 칩을 줄 끝으로 옮긴다.
// - 번호 링크:   본문의 LOG-605, TRN-14 같은 번호는 그 규칙 줄로 가는 링크가 된다(다른 페이지여도).
// - 펼침 상자:   `::: do 제목`(검정, 하는 것) · `::: dont 제목`(빨강, 하지 않는 것). `open`을 붙이면 처음부터 열림,
//                `| 3가지`처럼 끝에 짧은 메모. 같은 종류가 이어지면 한 상자로 묶인다.
// - 그림 판:     `::: figure 캡션` 안에 HTML 그림이나 코드 블록.
// - 관련 문서:   `::: refs` 안에 `- 분류: [제목](/policy/typing#s1) 설명` 목록 → 카드.
// - 화면 요소:   `::: parts` 안에 `1. **요소** `Button` 설명` 번호 목록 → 번호 동그라미(화면 설계서).
// - 화면 ID:     본문의 SCR-TRN-02는 그 화면 묶음으로 가는 링크가 된다.
// - 안내 상자:   VitePress 기본 `::: tip 제목`(회색), `::: warning 제목`(빨강).
import fs from 'node:fs'
import path from 'node:path'
import type MarkdownIt from 'markdown-it'

const CODE = /^[A-Z]{3}-\d{2,4}$/
const CODE_IN_TEXT = /(?<![\w-])((?:SCR-)?[A-Z]{3}-\d{2,4})(?![\w-])/g
const CODE_LINE = /^\s*(?:[-*]\s+|\d+\.\s+)?\*\*([A-Z]{3}-\d{2,4})\*\*/gm

// 정책서·서비스 페이지에서 규칙 줄(**LOG-605** …)을 찾아 번호 → 페이지 주소 표를 만든다.
// 화면 설계서에서는 화면 ID가 든 제목(## 4.2 따라 쓰기 · SCR-TRN-02 {#s4-2})을 찾아 scr-trn-02 → /screens/transcription#s4-2.
export function scanRules(docs: string): Record<string, string> {
  const map: Record<string, string> = {}
  for (const dir of ['policy', 'service', 'later']) {
    const abs = path.join(docs, dir)
    if (!fs.existsSync(abs)) continue
    for (const f of fs.readdirSync(abs).filter((f) => f.endsWith('.md')).sort()) {
      const src = fs.readFileSync(path.join(abs, f), 'utf8').replace(/```[\s\S]*?```/g, '')
      for (const m of src.matchAll(CODE_LINE)) {
        const id = m[1].toLowerCase()
        const page = `/${dir}/${f.replace(/\.md$/, '')}`
        if (map[id] && map[id] !== page) throw new Error(`규칙 번호 ${m[1]}가 두 페이지에 있어요: ${map[id]}, ${page}`)
        map[id] = page
      }
    }
  }
  const scr = path.join(docs, 'screens')
  if (fs.existsSync(scr)) {
    for (const f of fs.readdirSync(scr).filter((f) => f.endsWith('.md')).sort()) {
      const src = fs.readFileSync(path.join(scr, f), 'utf8')
      for (const m of src.matchAll(/^#{2,3} .*?\b(SCR-[A-Z]{3}-\d{2})\b.*\{#([\w-]+)\}\s*$/gm)) {
        const id = m[1].toLowerCase()
        if (!map[id]) map[id] = `/screens/${f.replace(/\.md$/, '')}#${m[2]}`
      }
    }
  }
  return map
}

const esc = (s: string) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;')

function currentPage(env: any): string {
  const rel = String(env?.relativePath ?? '')
  return '/' + rel.replace(/\.md$/, '').replace(/(^|\/)index$/, '$1')
}

export function wikiMarkdown(md: MarkdownIt, opts: { rules: Record<string, string>; base: string }) {
  // ---------- ::: do / dont / figure / refs ----------
  const BOX = /^:::\s*(do|dont|figure|refs|parts)(?:\s+(.*))?$/
  md.block.ruler.before(
    'fence',
    'wiki_box',
    (state, startLine, endLine, silent) => {
      const start = state.bMarks[startLine] + state.tShift[startLine]
      if (state.sCount[startLine] - state.blkIndent >= 4) return false
      const m = BOX.exec(state.src.slice(start, state.eMarks[startLine]).trim())
      if (!m) return false
      if (silent) return true
      let next = startLine
      let depth = 1
      while (++next < endLine) {
        const l = state.src.slice(state.bMarks[next] + state.tShift[next], state.eMarks[next]).trim()
        if (/^:::\s*$/.test(l)) {
          if (--depth === 0) break
        } else if (/^:::\s*\S/.test(l)) depth++
      }
      const oldParent = state.parentType
      const oldMax = state.lineMax
      state.parentType = 'container' as any
      state.lineMax = next
      const open = state.push('wiki_box_open', 'div', 1)
      open.block = true
      open.info = m[1]
      open.meta = { params: (m[2] ?? '').trim() }
      open.map = [startLine, next]
      state.md.block.tokenize(state, startLine + 1, next)
      const close = state.push('wiki_box_close', 'div', -1)
      close.block = true
      close.info = m[1]
      close.meta = open.meta
      state.parentType = oldParent
      state.lineMax = oldMax
      state.line = next + 1
      return true
    },
    { alt: ['paragraph', 'reference', 'blockquote', 'list'] },
  )

  md.renderer.rules.wiki_box_open = (tokens, idx, _o, env) => {
    const t = tokens[idx]
    const params: string = t.meta.params
    if (t.info === 'figure') return '<div class="figure">\n'
    if (t.info === 'refs') return '<div class="refs">\n'
    if (t.info === 'parts') return '<div class="parts">\n'
    const m = /^(open\s+)?(.*?)(?:\s+\|\s+(.*))?$/.exec(params)!
    const title = md.renderInline(m[2], env)
    const note = m[3] ? `<small>${md.renderInline(m[3], env)}</small>` : ''
    const prev = tokens[idx - 1]
    const group = prev?.type === 'wiki_box_close' && prev.info === t.info ? '' : `<div class="acc acc-${t.info}">`
    return `${group}<details class="${t.info}"${m[1] ? ' open' : ''}><summary>${title}${note}</summary><div class="body">\n`
  }
  md.renderer.rules.wiki_box_close = (tokens, idx, _o, env) => {
    const t = tokens[idx]
    if (t.info === 'figure') {
      const cap = t.meta.params ? `<p class="cap">${md.renderInline(t.meta.params, env)}</p>` : ''
      return `${cap}</div>\n`
    }
    if (t.info === 'refs' || t.info === 'parts') return '</div>\n'
    const next = tokens[idx + 1]
    const end = next?.type === 'wiki_box_open' && next.info === t.info ? '' : '</div>'
    return `</div></details>${end}\n`
  }

  // ---------- 표: 둥근 테두리 상자로 감싼다 ----------
  md.renderer.rules.table_open = (tokens, idx, o, _e, self) => '<div class="tbl">' + self.renderToken(tokens, idx, o)
  md.renderer.rules.table_close = (tokens, idx, o, _e, self) => self.renderToken(tokens, idx, o) + '</div>'

  md.core.ruler.push('wiki_rules', (state) => {
    const tokens = state.tokens
    const Token = state.Token
    const here = currentPage(state.env)
    const seen = new Set<string>()

    // ---------- 관련 문서 카드 ----------
    let inRefs = false
    for (const t of tokens) {
      if (t.type === 'wiki_box_open' && t.info === 'refs') inRefs = true
      else if (t.type === 'wiki_box_close' && t.info === 'refs') inRefs = false
      else if (inRefs && t.type === 'inline' && t.children) {
        const c = t.children
        const li = c.findIndex((x) => x.type === 'link_open')
        const lc = c.findIndex((x) => x.type === 'link_close')
        if (li < 0 || lc < li) continue
        const text = (xs: any[]) => xs.map((x) => (x.type === 'code_inline' ? x.content : x.content ?? '')).join('')
        const cat = text(c.slice(0, li)).replace(/[:：]\s*$/, '').trim()
        const desc = text(c.slice(lc + 1)).trim()
        const link = c[li]
        const href = link.attrGet('href') ?? ''
        link.attrJoin('class', 'ref')
        const ext = /^https?:/.test(href)
        const a = new Token('html_inline', '', 0)
        a.content = `<small>${esc(cat)}<i class="ext" aria-hidden="true">${ext ? '↗' : '→'}</i></small><b>`
        const b = new Token('html_inline', '', 0)
        b.content = `</b>${desc ? `<span>${esc(desc)}</span>` : ''}`
        t.children = [link, a, ...c.slice(li + 1, lc), b, c[lc]]
      }
    }

    for (let i = 0; i < tokens.length; i++) {
      const t = tokens[i]
      // ---------- 규칙 줄: **LOG-605**로 시작하는 목록 줄·문단 ----------
      let host: any = null
      if (t.type === 'list_item_open') host = t
      else if (t.type === 'paragraph_open' && tokens[i - 1]?.type !== 'list_item_open') host = t
      if (host) {
        const inline = host === t && t.type === 'list_item_open' ? tokens.slice(i + 1, i + 4).find((x) => x.type === 'inline') : tokens[i + 1]
        const c = inline?.children
        if (c) {
          let k = 0
          while (c[k]?.type === 'text' && c[k].content === '') k++
          if (c[k]?.type === 'strong_open' && c[k + 1]?.type === 'text' && c[k + 2]?.type === 'strong_close' && CODE.test(c[k + 1].content.trim())) {
            const code = c[k + 1].content.trim()
            const id = code.toLowerCase()
            if (!seen.has(id) && !host.attrGet('id')) {
              seen.add(id)
              host.attrSet('id', id)
              c.splice(k, 3)
              if (c[k]?.type === 'text') c[k].content = c[k].content.replace(/^\s+/, '')
              const chip = new Token('html_inline', '', 0)
              chip.content = ` <a class="rid" href="#${id}">${code}</a>`
              c.push(chip)
            }
          }
        }
      }
    }

    // ---------- 본문 속 번호 → 그 규칙 줄 링크 ----------
    for (let i = 0; i < tokens.length; i++) {
      const t = tokens[i]
      if (t.type !== 'inline' || !t.children || tokens[i - 1]?.type === 'heading_open') continue
      const out: any[] = []
      let inLink = 0
      for (const x of t.children) {
        if (x.type === 'link_open') inLink++
        if (x.type === 'link_close') inLink--
        if (x.type !== 'text' || inLink > 0 || !CODE_IN_TEXT.test(x.content)) {
          out.push(x)
          continue
        }
        CODE_IN_TEXT.lastIndex = 0
        let last = 0
        for (const m of x.content.matchAll(CODE_IN_TEXT)) {
          const id = m[1].toLowerCase()
          const page = opts.rules[id]
          if (!page) continue
          if (m.index! > last) {
            const s = new Token('text', '', 0)
            s.content = x.content.slice(last, m.index)
            out.push(s)
          }
          // 규칙 번호는 페이지 + #번호, 화면 ID는 페이지#묶음
          const [p2, h2] = page.includes('#') ? page.split('#') : [page, id]
          const open = new Token('link_open', 'a', 1)
          open.attrs = [['href', p2 === here ? `#${h2}` : `${p2}#${h2}`], ['class', 'rlink']]
          const txt = new Token('text', '', 0)
          txt.content = m[1]
          out.push(open, txt, new Token('link_close', 'a', -1))
          last = m.index! + m[0].length
        }
        if (last < x.content.length) {
          const s = new Token('text', '', 0)
          s.content = x.content.slice(last)
          out.push(s)
        }
      }
      CODE_IN_TEXT.lastIndex = 0
      t.children = out
    }

    // ---------- HTML 그림 속 위키 주소에 base를 붙인다 ----------
    const base = opts.base.replace(/\/$/, '')
    const fix = (s: string) => s.replace(new RegExp(`href="/(?!/|${base.slice(1)}/)`, 'g'), `href="${base}/`)
    for (const t of tokens) {
      if (t.type === 'html_block') t.content = fix(t.content)
      if (t.type === 'inline') for (const x of t.children ?? []) if (x.type === 'html_inline') x.content = fix(x.content)
    }
  })
}
