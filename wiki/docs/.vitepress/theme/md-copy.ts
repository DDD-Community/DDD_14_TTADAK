// "Markdown 복사": 지금 페이지 본문을 AI에 붙여 넣기 좋은 Markdown으로 바꾼다.
// 화면 그림(HTML)은 빼고 캡션만 남긴다. 규칙 번호는 글자로 남는다.

const inline = (el: Element): string => {
  const c = el.cloneNode(true) as Element
  c.querySelectorAll('.header-anchor, ul, ol, .body').forEach((x) => x.remove())
  c.querySelectorAll('code').forEach((x) => x.replaceWith('`' + x.textContent + '`'))
  c.querySelectorAll('b, strong').forEach((x) => x.replaceWith('**' + x.textContent + '**'))
  return (c.textContent ?? '').replace(/\s+/g, ' ').trim()
}

export function toMarkdown(root: Element): string {
  const out: string[] = []
  // 목록은 한 덩어리(줄 사이 빈 줄 없음), 나머지 덩어리 사이에는 빈 줄을 둔다
  const list = (el: Element, depth: number, lines: string[] = []) => {
    const ordered = el.tagName === 'OL'
    ;[...el.children].forEach((li, i) => {
      if (li.tagName !== 'LI') return
      lines.push('  '.repeat(depth) + (ordered ? `${i + 1}. ` : '- ') + inline(li))
      li.querySelectorAll(':scope > ul, :scope > ol').forEach((sub) => list(sub, depth + 1, lines))
    })
    if (depth === 0) out.push(lines.join('\n'))
  }
  const walk = (node: Element) => {
    for (const el of [...node.children]) {
      const t = el.tagName
      if (el.matches('.header-anchor, script, style')) continue
      // 움직여 보기 같은 부품은 data-md에 적은 한 줄로 바꾼다
      if (el.matches('[data-md]')) {
        out.push(el.getAttribute('data-md') ?? '')
        continue
      }
      if (t === 'H1') out.push('# ' + inline(el))
      else if (t === 'H2') out.push('## ' + inline(el))
      else if (t === 'H3') out.push('### ' + inline(el))
      else if (t === 'H4') out.push('#### ' + inline(el))
      else if (t === 'P') {
        const s = inline(el)
        if (s) out.push(s)
      } else if (t === 'UL' || t === 'OL') list(el, 0)
      else if (t === 'TABLE') {
        const rows = [...(el as HTMLTableElement).rows]
        const lines = rows.map((r) => '| ' + [...r.cells].map(inline).join(' | ') + ' |')
        if (rows[0]) lines.splice(1, 0, '|' + ' --- |'.repeat(rows[0].cells.length))
        out.push(lines.join('\n'))
      } else if (t === 'PRE') out.push('```\n' + (el.textContent ?? '').trim() + '\n```')
      else if (t === 'DETAILS') {
        const s = el.querySelector('summary')
        const note = s?.querySelector('small')?.textContent ?? ''
        const title = s ? inline(s).replace(note, '').trim() : ''
        out.push(el.classList.contains('dont') ? `**${title}** (하지 않는 것)` : `**${title}**`)
        walk(el.querySelector('.body') ?? el)
      } else if (el.matches('.custom-block')) {
        const title = el.querySelector('.custom-block-title')
        const warn = el.matches('.warning, .danger')
        if (title) out.push(warn ? `**주의: ${inline(title)}**` : `**${inline(title)}**`)
        ;[...el.children].filter((x) => x !== title).forEach((x) => {
          const wrap = document.createElement('div')
          wrap.append(x.cloneNode(true))
          walk(wrap)
        })
      } else if (el.matches('.figure')) {
        const cap = el.querySelector(':scope > .cap')
        if (cap) out.push('(그림) ' + inline(cap))
        el.querySelectorAll('pre').forEach((pre) => out.push('```\n' + (pre.textContent ?? '').trim() + '\n```'))
      } else if (el.matches('.refs')) {
        const lines = [...el.querySelectorAll('a.ref')].map((a) => {
          const cat = a.querySelector('small')?.textContent?.replace(/[→↗]/g, '').trim()
          const title = a.querySelector('b')?.textContent?.trim()
          const desc = a.querySelector('span')?.textContent?.trim()
          return `- ${cat} · ${title}${desc ? ` — ${desc}` : ''} (${decodeURI((a as HTMLAnchorElement).href)})`
        })
        out.push(lines.join('\n'))
      } else walk(el)
    }
  }
  walk(root)
  return out.join('\n\n').replace(/\n{3,}/g, '\n\n').trim() + '\n'
}
