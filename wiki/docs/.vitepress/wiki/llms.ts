// AI에 넘길 파일을 만든다.
// - llms.txt: 페이지 목록(제목, 한 줄 설명, 주소)
// - llms-full.txt: 서비스·정책서·화면 설계서 탭 전체 본문. 그림(HTML)은 빼고 캡션만 남긴다.
import fs from 'node:fs'
import path from 'node:path'
import { allPages, tabs } from './nav'

function readPage(docs: string, link: string) {
  const file = path.join(docs, link.endsWith('/') ? `${link}index.md` : `${link}.md`)
  const src = fs.readFileSync(file, 'utf8')
  const fm = /^---\n([\s\S]*?)\n---\n/.exec(src)
  const get = (k: string) => {
    const m = fm && new RegExp(`^${k}:\\s*(.*)$`, 'm').exec(fm[1])
    return m ? m[1].replace(/^"(.*)"$/, '$1').replace(/\\"/g, '"') : ''
  }
  return { title: get('title'), description: get('description'), body: fm ? src.slice(fm[0].length) : src }
}

function toPlain(body: string, site: string) {
  const out: string[] = []
  let inFigure = false
  let inFence = false
  for (const line of body.split('\n')) {
    if (line.startsWith('```')) inFence = !inFence
    if (inFence || line.startsWith('```')) {
      out.push(line)
      continue
    }
    let m: RegExpExecArray | null
    if ((m = /^:::\s*figure\s*(.*)$/.exec(line))) {
      inFigure = true
      if (m[1]) out.push(`(그림) ${m[1]}`)
      continue
    }
    if ((m = /^:::\s*(do|dont)\s+(?:open\s+)?(.*?)(?:\s+\|\s+.*)?$/.exec(line))) {
      out.push(m[1] === 'dont' ? `**${m[2]}** (하지 않는 것)` : `**${m[2]}**`)
      continue
    }
    if ((m = /^:::\s*(tip|info|warning|danger)\s+(.*)$/.exec(line))) {
      out.push(m[1] === 'warning' || m[1] === 'danger' ? `**주의: ${m[2]}**` : `**${m[2]}**`)
      continue
    }
    if (/^:::\s*refs/.test(line)) {
      out.push('관련 문서:')
      continue
    }
    if (/^:::\s*$/.test(line)) {
      inFigure = false
      continue
    }
    if (inFigure && line.trim().startsWith('<')) continue
    // 움직여 보기 부품은 글로 바꾼다(규칙은 페이지 글이 기준)
    if (/^<Try[A-Z]\w*\s*\/>$/.test(line.trim())) {
      out.push('(움직여 보기: 위키 페이지에서 예시 문장을 직접 쳐 볼 수 있어요)')
      continue
    }
    out.push(
      line
        .replace(/\s*\{#[\w-]+\}\s*$/, '')
        .replace(/\]\((\/[^)\s]*)\)/g, `](${site}$1)`),
    )
  }
  return out.join('\n').replace(/\n{3,}/g, '\n\n').trim()
}

export function writeLlms(docs: string, outDir: string, site: string) {
  const index: string[] = ['# 따닥 위키', '', '> 따닥 기획·정책 라이브 위키 (DDD 14기 WEB 1팀). 개발과 디자인은 이 위키를 기준으로 진행해요.', '']
  index.push('서비스·정책서·화면 설계서 전체 본문: ' + `${site}/llms-full.txt`, '')
  index.push('디자인 시스템(색·글자·간격·효과·컴포넌트, 따로 된 사이트): ' + `${site}/design-system/`, '')
  const full: string[] = ['# 따닥 위키 (서비스·정책서·화면 설계서 전체 본문)', '', `출처: ${site}/`, '']
  for (const t of tabs) {
    index.push(`## ${t.text}`, '')
    for (const g of t.groups) {
      for (const it of g.items) {
        const p = readPage(docs, it.link)
        index.push(`- [${p.title || it.text}](${site}${it.link})${p.description ? `: ${p.description}` : ''}`)
      }
    }
    index.push('')
  }
  for (const it of allPages.filter((p) => p.tab === '서비스' || p.tab === '정책서' || p.tab === '화면 설계서')) {
    const p = readPage(docs, it.link)
    full.push(`---`, '', `# ${p.title || it.text}`, '', `주소: ${site}${it.link}`, '')
    if (p.description) full.push(p.description, '')
    full.push(toPlain(p.body, site), '')
  }
  fs.writeFileSync(path.join(outDir, 'llms.txt'), index.join('\n').trim() + '\n')
  fs.writeFileSync(path.join(outDir, 'llms-full.txt'), full.join('\n').trim() + '\n')
}
