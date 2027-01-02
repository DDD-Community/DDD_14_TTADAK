<script setup lang="ts">
// 위키 화면 틀: 머리줄(이름·화면 모드·GitHub) + 위쪽 탭, 탭마다 바뀌는 왼쪽 메뉴, 본문, 오른쪽 "이 페이지에서" 목차.
import { Content, useData, useRoute, withBase } from 'vitepress'
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { tabs } from '../wiki/nav'
import { toMarkdown } from './md-copy'

const { page, frontmatter, theme, isDark } = useData()
const route = useRoute()

// 지금 페이지 주소: 'policy/upload.md' → '/policy/upload', 'decisions/index.md' → '/decisions/'
const here = computed(() => '/' + page.value.relativePath.replace(/\.md$/, '').replace(/(^|\/)index$/, '$1'))
const tab = computed(() => tabs.find((t) => new RegExp(t.match).test(here.value)))
const flat = computed(() => (tab.value?.groups ?? []).flatMap((g) => g.items.map((i) => ({ ...i, group: g.text }))))
const pos = computed(() => flat.value.findIndex((i) => i.link === here.value))
const prev = computed(() => (pos.value > 0 ? flat.value[pos.value - 1] : null))
const next = computed(() => (pos.value >= 0 && pos.value < flat.value.length - 1 ? flat.value[pos.value + 1] : null))
const crumb = computed(() => {
  const g = flat.value[pos.value]?.group ?? tab.value?.text ?? ''
  return g.replace(/^\d+\s+/, '')
})
const title = computed(() => frontmatter.value.title || page.value.title)
const isDoc = computed(() => ['service', 'policy', 'screens', 'decisions'].includes(tab.value?.key ?? ''))

// 한 줄 설명의 `코드`와 **굵게**만 바꾼다
const escapeHtml = (s: string) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
const lede = computed(() =>
  escapeHtml(frontmatter.value.description ?? '')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/\*\*([^*]+)\*\*/g, '<b>$1</b>'),
)

const updated = computed(() => {
  const t = page.value.lastUpdated
  if (!t) return ''
  const d = new Date(t)
  const p = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`
})
const editUrl = computed(() => theme.value.editLink?.pattern.replace(':path', page.value.relativePath))

const toggleDark = () => {
  isDark.value = !isDark.value
}

// ---------- 옛 주소 → 새 주소 ----------
const CHAPTER: Record<number, string> = {
  1: 'files', 2: 'extract', 3: 'extract', 4: 'extract', 5: 'session-split', 6: 'sentence-split',
  7: 'typing', 8: 'blanks', 9: 'progress', 10: 'recall', 11: 'time',
}
const isDsRedirect = computed(() => String(frontmatter.value.redirect || '').startsWith('/design-system'))
function redirectTarget(): string | null {
  const to = frontmatter.value.redirect
  if (!to) return null
  const hash = decodeURIComponent(location.hash.slice(1))
  if (to === 'logic') {
    const rule = (theme.value.rules ?? {})[hash]
    if (rule) return `${rule}#${hash}`
    const ch = /^_(\d+)-/.exec(hash)
    if (ch && CHAPTER[+ch[1]]) return `/policy/${CHAPTER[+ch[1]]}`
    return '/policy/how-to-read'
  }
  return to + (hash && !to.includes('#') ? `#${hash}` : '')
}

// ---------- 이 페이지에서(목차) ----------
interface Head { id: string; text: string; level: number }
const heads = ref<Head[]>([])
const now = ref('')
const nowGroup = ref('')
const groupsOfToc = computed(() => {
  const out: { head: Head; kids: Head[] }[] = []
  for (const h of heads.value) {
    if (h.level === 2 || !out.length) out.push({ head: h, kids: [] })
    else out[out.length - 1].kids.push(h)
  }
  return out
})
let headEls: HTMLElement[] = []

function buildToc() {
  const root = document.querySelector('.doc-body')
  headEls = root ? ([...root.querySelectorAll('h2, h3')] as HTMLElement[]).filter((h) => h.id && !h.closest('details, .figure')) : []
  heads.value = headEls.map((h) => {
    const c = h.cloneNode(true) as HTMLElement
    c.querySelectorAll('.header-anchor').forEach((a) => a.remove())
    return { id: h.id, text: (c.textContent ?? '').trim(), level: h.tagName === 'H2' ? 2 : 3 }
  })
  mark()
}
function mark() {
  if (!headEls.length) return
  let cur = headEls[0]
  for (const h of headEls) {
    if (h.getBoundingClientRect().top - 150 <= 0) cur = h
    else break
  }
  now.value = cur.id
  let i = headEls.indexOf(cur)
  while (i >= 0 && headEls[i].tagName !== 'H2') i--
  nowGroup.value = i >= 0 ? headEls[i].id : ''
}

// 주소가 규칙 줄(#log-605)을 가리키면 그 줄을 칠하고, 접힌 상자 안이면 상자를 열고 그 줄로 간다.
// VitePress는 주소를 history로 바꿔 :target이 맞지 않을 때가 있어 클래스로 칠한다.
function revealHash(scroll = false) {
  document.querySelectorAll('.is-target').forEach((x) => x.classList.remove('is-target'))
  const id = decodeURIComponent(location.hash.slice(1))
  if (!id) return
  let el = document.getElementById(id)
  // 옛 제목 주소(#_4-2-따라-쓰기-·-scr-trn-02, #사용자-흐름)를 새 주소(#s4-2, #flow)로 바꿔 준다
  if (!el) {
    const num = /^_((?:\d+-)+(?:[a-z]-)?)/.exec(id)
    // 페이지 머리말의 aliases(옛 주소 → 새 주소)를 먼저 본다
    const alias = (frontmatter.value.aliases ?? {})[id]
    const alt = alias ?? (num ? 's' + num[1].replace(/-$/, '') : id === '사용자-흐름' ? 'flow' : null)
    const scr = /scr-[a-z]{3}-\d{2}/.exec(id)
    const byScr = scr ? (theme.value.rules ?? {})[scr[0]] : null
    el = (alt && document.getElementById(alt)) || (byScr && document.getElementById(byScr.split('#')[1])) || null
    if (!el) return
    history.replaceState(history.state, '', '#' + el.id)
    scroll = true
  }
  if (el.matches('li, p')) el.classList.add('is-target')
  const d = el.closest('details')
  if (d && !d.open) d.open = true
  if (d || scroll) requestAnimationFrame(() => el.scrollIntoView({ block: 'start' }))
}

// ---------- Markdown 복사 ----------
const toast = ref('')
let toastTimer: ReturnType<typeof setTimeout> | undefined
function say(m: string) {
  toast.value = m
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => (toast.value = ''), 2200)
}
async function copyMd() {
  const root = document.querySelector('.doc-body')
  if (!root) return
  const desc = frontmatter.value.description ? `${frontmatter.value.description}\n\n` : ''
  const text = `# ${title.value}\n\n${desc}${toMarkdown(root)}\n출처: ${location.origin}${location.pathname}\n`
  try {
    await navigator.clipboard.writeText(text)
    say('Markdown을 복사했어요')
  } catch {
    say('복사하지 못했어요. 브라우저에서 복사를 허용해 주세요')
  }
}

const onHash = () => revealHash()
let raf = 0
const onScroll = () => {
  cancelAnimationFrame(raf)
  raf = requestAnimationFrame(mark)
}
onMounted(() => {
  const to = redirectTarget()
  if (to) {
    location.replace(withBase(to))
    return
  }
  buildToc()
  // 처음 열 때: 목차가 그려진 뒤 다시 그 줄로 간다
  revealHash(true)
  // 그림이 늦게 들어와 자리가 밀리면, 다 불러온 뒤 한 번 더 그 줄로 간다(그사이 사용자가 스크롤하지 않았을 때만)
  if (location.hash && document.readyState !== 'complete') {
    let moved = false
    const stop = () => (moved = true)
    for (const ev of ['wheel', 'touchmove', 'keydown']) addEventListener(ev, stop, { once: true, passive: true })
    addEventListener('load', () => !moved && revealHash(true), { once: true })
  }
  addEventListener('scroll', onScroll, { passive: true })
  addEventListener('hashchange', onHash)
})
onUnmounted(() => {
  removeEventListener('scroll', onScroll)
  removeEventListener('hashchange', onHash)
})
watch(
  () => route.path,
  () =>
    nextTick(() => {
      const to = redirectTarget()
      if (to) return location.replace(withBase(to))
      buildToc()
      revealHash()
      document.querySelectorAll<HTMLDetailsElement>('details.mnav, details.mtoc').forEach((d) => (d.open = false))
    }),
)
</script>

<template>
  <div class="wiki" :class="{ 'is-doc': isDoc }">
    <header class="top">
      <div class="top-in">
        <nav class="brand-switch" aria-label="사이트 전환">
          <a class="brand" :href="withBase('/policy/how-to-read')" aria-current="page"><span class="brand-mark">따</span>따닥 위키</a>
          <span class="brand-sep" aria-hidden="true">|</span>
          <!-- 디자인 시스템은 위키 밖의 따로 된 사이트(public/design-system)라 VitePress 라우터를 거치지 않게 target을 붙여요 -->
          <a class="brand-alt" :href="withBase('/design-system/')" target="_self">따닥 디자인 시스템</a>
        </nav>
        <div class="top-tools">
          <button class="icon-btn" type="button" :aria-label="isDark ? '밝은 화면으로' : '어두운 화면으로'" @click="toggleDark">
            <svg v-if="isDark" viewBox="0 0 16 16" aria-hidden="true"><circle cx="8" cy="8" r="3" /><path d="M8 1.5v1.5M8 13v1.5M1.5 8H3M13 8h1.5M3.4 3.4l1 1M11.6 11.6l1 1M3.4 12.6l1-1M11.6 4.4l1-1" /></svg>
            <svg v-else viewBox="0 0 16 16" aria-hidden="true"><path d="M13.5 9.5A5.5 5.5 0 0 1 6.5 2.5a5.5 5.5 0 1 0 7 7z" /></svg>
          </button>
          <a class="icon-btn" href="https://github.com/DDD-Community/DDD_14_TTADAK/tree/main/wiki" target="_blank" rel="noopener" aria-label="GitHub에서 보기">
            <svg viewBox="0 0 16 16" aria-hidden="true" class="fill"><path d="M8 .7a7.3 7.3 0 0 0-2.3 14.2c.4.1.5-.2.5-.4v-1.3c-2 .4-2.5-.9-2.5-.9-.3-.8-.8-1-.8-1-.7-.5 0-.5 0-.5.7 0 1.1.8 1.1.8.7 1.1 1.7.8 2.1.6 0-.5.3-.8.5-1-1.6-.2-3.3-.8-3.3-3.6 0-.8.3-1.5.8-2-.1-.2-.3-1 .1-2 0 0 .6-.2 2 .8a7 7 0 0 1 3.7 0c1.4-1 2-.8 2-.8.4 1 .1 1.8.1 2 .5.5.8 1.2.8 2 0 2.8-1.7 3.4-3.3 3.6.3.2.5.7.5 1.4v2.1c0 .2.1.5.5.4A7.3 7.3 0 0 0 8 .7z" /></svg>
          </a>
        </div>
      </div>
      <nav class="tabs" aria-label="위키 영역">
        <a
          v-for="t in tabs"
          :key="t.key"
          :href="withBase(t.link)"
          :class="{ on: tab?.key === t.key }"
          :aria-current="tab?.key === t.key ? 'page' : undefined"
        >
          <svg viewBox="0 0 16 16" aria-hidden="true">
            <template v-if="t.icon === 'home'"><path d="M2.5 7 8 2.5 13.5 7v6.5h-11z" /><path d="M6.5 13.5v-4h3v4" /></template>
            <template v-else-if="t.icon === 'doc'"><path d="M3.5 2.5h6l3 3v8h-9z" /><path d="M9.5 2.5v3h3M5.5 8.5h5M5.5 11h5" /></template>
            <template v-else-if="t.icon === 'screen'"><rect x="2.5" y="3" width="11" height="10" rx="1.5" /><path d="M2.5 6h11M6 6v7" /></template>
            <template v-else-if="t.icon === 'later'"><path d="M2.5 8h10M9 4.5 12.5 8 9 11.5" /></template>
            <template v-else-if="t.icon === 'check'"><path d="M3.5 2.5h9v11h-9z" /><path d="m5.8 8 1.6 1.6 3-3.2" /></template>
            <template v-else><circle cx="8" cy="8" r="5.5" /><path d="M8 5v3.2l2 1.3" /></template>
          </svg>
          {{ t.text }}
        </a>
      </nav>
    </header>

    <div class="wrap">
      <nav class="side" aria-label="위키 메뉴">
        <template v-for="g in tab?.groups ?? []" :key="g.text">
          <h4>{{ g.text }}</h4>
          <ul>
            <li v-for="it in g.items" :key="it.link">
              <a :href="withBase(it.link)" :class="{ on: it.link === here }" :aria-current="it.link === here ? 'page' : undefined">{{ it.text }}</a>
            </li>
          </ul>
        </template>
        <div v-if="isDoc" class="ai">
          <b>AI에게 줄 때</b>
          페이지마다 "Markdown 복사"로 본문을 넘기고, 위키 전체는 <a :href="withBase('/llms.txt')">llms.txt</a>와
          <a :href="withBase('/llms-full.txt')">llms-full.txt</a>로 넘겨요. 답에 규칙 번호(<code>LOG-605</code>)를 붙이게 하면 눌러서 바로 맞는지 볼 수 있어요.
        </div>
      </nav>

      <main>
        <article class="page">
          <template v-if="page.isNotFound">
            <h1>페이지를 찾지 못했어요</h1>
            <p class="lede">주소가 바뀌었을 수 있어요. 위쪽 탭이나 왼쪽 메뉴에서 찾아 주세요.</p>
            <p><a class="glink" :href="withBase('/policy/how-to-read')">위키 읽는 법으로 가기</a></p>
          </template>
          <template v-else-if="frontmatter.redirect">
            <h1>{{ title }}</h1>
            <p class="lede">{{ here === '/' ? '위키 읽는 법으로 이동해요.' : isDsRedirect ? '디자인 시스템은 따로 된 사이트로 옮겼어요. 잠시 뒤 새 주소로 이동해요.' : '이 문서는 새 위키로 옮겼어요. 잠시 뒤 새 주소로 이동해요.' }}</p>
            <p><a class="glink" :href="withBase(frontmatter.redirect === 'logic' ? '/policy/how-to-read' : frontmatter.redirect)" :target="isDsRedirect ? '_self' : undefined">바로 가기</a></p>
          </template>
          <template v-else>
            <details class="mnav acc">
              <summary>{{ tab?.text }} 메뉴</summary>
              <div class="body">
                <template v-for="g in tab?.groups ?? []" :key="g.text">
                  <b v-if="(tab?.groups.length ?? 0) > 1">{{ g.text }}</b>
                  <a v-for="it in g.items" :key="it.link" :href="withBase(it.link)" :class="{ on: it.link === here }">{{ it.text }}</a>
                </template>
              </div>
            </details>
            <div class="crumb">
              <span>{{ tab?.text }}</span>
              <template v-if="crumb && crumb !== tab?.text"><span aria-hidden="true">›</span><span>{{ crumb }}</span></template>
            </div>
            <div class="head">
              <h1>{{ title }}</h1>
              <button class="md-copy" type="button" @click="copyMd">⧉ Markdown 복사</button>
            </div>
            <p v-if="frontmatter.description" class="lede" v-html="lede"></p>
            <details v-if="heads.length > 1" class="mtoc acc">
              <summary>이 페이지 목차</summary>
              <div class="body">
                <a v-for="h in heads" :key="h.id" :href="`#${h.id}`" :class="'l' + h.level">{{ h.text }}</a>
              </div>
            </details>
            <Content class="doc-body doc" :class="{ v2: isDoc || tab?.key === 'changelog' }" />
            <nav v-if="prev || next" class="pager" aria-label="이전·다음 페이지">
              <a v-if="prev" :href="withBase(prev.link)"><small>이전</small>‹ {{ prev.text }}</a>
              <span v-else class="empty"></span>
              <a v-if="next" class="next" :href="withBase(next.link)"><small>다음</small>{{ next.text }} ›</a>
              <span v-else class="empty"></span>
            </nav>
            <footer class="page-foot">
              <span v-if="updated">마지막 수정 {{ updated }}</span>
              <a v-if="editUrl" :href="editUrl" target="_blank" rel="noopener">이 페이지 고치기 ↗</a>
            </footer>
          </template>
        </article>
      </main>

      <aside class="toc" aria-label="이 페이지 목차">
        <p v-if="heads.length > 1" class="toc-h">
          <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true"><path d="M2 4h12M5 8h9M5 12h9" /></svg>
          이 페이지에서
        </p>
        <ol>
          <li v-for="g in groupsOfToc" :key="g.head.id" class="grp">
            <a :href="`#${g.head.id}`" :class="{ now: now === g.head.id, 'now-grp': nowGroup === g.head.id }">{{ g.head.text }}</a>
            <div v-if="g.kids.length" class="kids">
              <a v-for="k in g.kids" :key="k.id" :href="`#${k.id}`" :class="{ now: now === k.id }">{{ k.text }}</a>
            </div>
          </li>
        </ol>
      </aside>
    </div>
    <div v-if="toast" class="toast" role="status">{{ toast }}</div>
  </div>
</template>
