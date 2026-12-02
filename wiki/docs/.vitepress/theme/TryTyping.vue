<script setup lang="ts">
// 움직여 보기: 따라 쓰기 입력 비교(LOG-702–710)를 직접 쳐 보며 확인한다.
// 규칙 확인용이다. 화면 모양·색·모션은 디자인에서 정한다. 규칙이 바뀌면 이 파일도 함께 고친다.
import { useData, withBase } from 'vitepress'
import { computed, nextTick, ref } from 'vue'

const SENTENCES = [
  '광계 Ⅰ / 반응 중심 P700 / 700nm 빛을 가장 잘 흡수',
  '① 엽록체(葉綠體)에서 CO₂와 H₂O로 포도당을 만든다.',
  '“광합성”은 1–3주차에 배운다…',
  '빛·물·이산화 탄소가 쓰인다.',
]
const OVER_MAX = 10

// ---------- 칠 글 만들기(LOG-702·703·704) ----------
const MAP: Record<string, string> = {
  '“': '"', '”': '"', '„': '"', '″': '"',
  '‘': "'", '’': "'", '‚': "'", '′': "'",
  '–': '-', '—': '-', '−': '-', '‐': '-',
  '…': '...', '～': '~', '〜': '~', '×': 'x', '÷': '/', '₩': '\\',
}
function toKey(ch: string): string {
  if (MAP[ch] != null) return MAP[ch]
  const cp = ch.codePointAt(0) ?? 0
  // 첨자 숫자, 로마 숫자, 단위 문자 → 키보드 글자
  if ((cp >= 0x2070 && cp <= 0x209f) || '¹²³'.includes(ch) || (cp >= 0x2160 && cp <= 0x217f) || (cp >= 0x3380 && cp <= 0x33ff))
    return ch.normalize('NFKC')
  // 악센트 글자 → 악센트 뺀 글자
  if (cp >= 0xc0 && cp <= 0x24f) return ch.normalize('NFD').replace(/[̀-ͯ]/g, '')
  return ch
}
// 키보드로 칠 수 있는 글자: 영문 자판 글자, 한글 음절, 한글 자모(ㆍ 같은 옛 글자는 뺌)
const typable = (c: string) => /^[\x20-\x7e가-힣ㄱ-ㅣ]$/.test(c)
function clean(s: string, target: boolean): string {
  if (target) s = s.replace(/\(\s*[㐀-䶿一-鿿]+\s*\)/g, '').replace(/ \/ /g, ' ')
  let out = ''
  for (const ch of s) for (const c of toKey(ch)) if (typable(c)) out += c
  out = out.replace(/ {2,}/g, ' ').replace(/^ /, '')
  return target ? out.trim() : out
}

// ---------- 상태 ----------
const { theme } = useData()
const idx = ref(0)
const done = ref<boolean[]>(SENTENCES.map(() => false))
const raw = ref('')
const composing = ref(false)
const shaking = ref(false)
const showKey = ref(false)
const first = ref(new Map<number, boolean>()) // 칸마다 처음 판정(LOG-710)
const log = ref<{ text: string; code?: string }[]>([])
const input = ref<HTMLInputElement | null>(null)

const src = computed(() => SENTENCES[idx.value])
const goal = computed(() => clean(src.value, true))
const typed = computed(() => clean(raw.value, false))
const compAt = computed(() => (composing.value && typed.value.length ? typed.value.length - 1 : -1))

type Cell = { ch: string; st: 'ok' | 'bad' | 'comp' | 'yet' | 'over' }
const cells = computed<Cell[]>(() => {
  const g = goal.value
  const t = typed.value
  const out: Cell[] = []
  for (let i = 0; i < Math.max(g.length, t.length); i++) {
    if (i >= t.length) out.push({ ch: g[i], st: 'yet' })
    else if (i >= g.length) out.push({ ch: t[i], st: 'over' })
    else if (i === compAt.value) out.push({ ch: t[i], st: 'comp' })
    else out.push({ ch: t[i], st: t[i] === g[i] ? 'ok' : 'bad' })
  }
  return out
})
const hasBad = computed(() => cells.value.some((c) => c.st === 'bad' || c.st === 'over'))
const accuracy = computed(() => {
  const n = first.value.size
  if (!n) return null
  const ok = [...first.value.values()].filter(Boolean).length
  return { pct: Math.floor((ok / n) * 100), ok, n }
})
// 한/영 키: 한글 칸에 영문을(또는 반대로) 3칸 넘게 이어 쳤을 때
const hanEng = computed(() => {
  const g = goal.value
  const t = typed.value
  const ko = (c: string) => /[가-힣ㄱ-ㅣ]/.test(c)
  const en = (c: string) => /[A-Za-z]/.test(c)
  let run = 0
  for (let i = 0; i < Math.min(g.length, t.length); i++) {
    if (i === compAt.value) break
    run = (ko(g[i]) && en(t[i])) || (en(g[i]) && ko(t[i])) ? run + 1 : 0
    if (run >= 3) return true
  }
  return false
})

const ruleHref = (code: string) => {
  const id = code.toLowerCase()
  const page = (theme.value.rules ?? {})[id]
  return page ? withBase(`${page}#${id}`) : undefined
}
function say(text: string, code?: string) {
  const last = log.value[0]
  if (last && last.text === text) return
  log.value = [{ text, code }, ...log.value].slice(0, 4)
}
let shakeTimer: ReturnType<typeof setTimeout> | undefined
function shake(text: string) {
  say(text, 'LOG-708')
  // 이미 흔드는 중이어도 처음부터 다시 흔든다
  clearTimeout(shakeTimer)
  shaking.value = false
  setTimeout(() => {
    shaking.value = true
    shakeTimer = setTimeout(() => (shaking.value = false), 400)
  }, 0)
}
const show = (c: string) => (c === ' ' ? '띄어쓰기' : `'${c}'`)

// 판정이 난 칸의 처음 결과를 적고, 새로 틀린 칸을 알린다
function judge() {
  const g = goal.value
  const t = typed.value
  for (let i = 0; i < Math.min(g.length, t.length); i++) {
    if (i === compAt.value || first.value.has(i)) continue
    first.value.set(i, t[i] === g[i])
    if (t[i] !== g[i]) say(`${i + 1}번째 칸 ${show(g[i])}에 ${show(t[i])} → 틀림. 뒤는 계속 칠 수 있어요`, 'LOG-705')
  }
  if (compAt.value >= 0 && t !== g) say(`${compAt.value + 1}번째 칸은 조합 중 → 아직 판정하지 않아요`, 'LOG-706')
}

function next() {
  done.value[idx.value] = true
  say(composing.value ? '조합 중이지만 칠 글과 같아짐 → 일치, 다음 문장으로' : '칠 글과 같아짐 → 일치, 다음 문장으로', 'LOG-707')
  // 조합을 끝내고 다음 문장을 빈 칸으로 연다
  input.value?.blur()
  composing.value = false
  idx.value = (idx.value + 1) % SENTENCES.length
  reset(false)
  nextTick(() => input.value?.focus())
}
function reset(clearLog = true) {
  raw.value = ''
  if (input.value) input.value.value = ''
  first.value = new Map()
  if (clearLog) log.value = []
}
function pick(i: number) {
  idx.value = i
  reset()
  nextTick(() => input.value?.focus())
}

function after(inserted: boolean) {
  judge()
  if (typed.value === goal.value && goal.value) return next()
  if (inserted && compAt.value < 0 && typed.value.length >= goal.value.length && hasBad.value)
    shake('끝 칸에 닿았는데 틀린 칸이 있어요 → 흔들고 넘어가지 않아요')
}
function onInput(e: Event) {
  const el = e.target as HTMLInputElement
  raw.value = el.value
  const type = (e as InputEvent).inputType ?? ''
  after(!type.startsWith('delete'))
}
function onCompStart() {
  composing.value = true
}
function onCompEnd(e: CompositionEvent) {
  composing.value = false
  raw.value = (e.target as HTMLInputElement).value
  after(true)
}
function onBeforeInput(e: InputEvent) {
  if (!e.inputType.startsWith('insert') || e.inputType === 'insertCompositionText') return
  if (e.inputType === 'insertFromPaste' || e.inputType === 'insertFromDrop') return
  if (typed.value.length - goal.value.length >= OVER_MAX) {
    e.preventDefault()
    shake(`칠 글보다 ${OVER_MAX}자 넘게 쳤어요 → 더 받지 않고 흔들어요`)
  }
}
function onKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter') {
    e.preventDefault()
    if (hasBad.value) shake('틀린 칸이 있는 채로 Enter → 흔들고 넘어가지 않아요')
    return
  }
  // 커서는 끝에만 둔다
  if (['ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown', 'Home', 'End'].includes(e.key) || ((e.metaKey || e.ctrlKey) && e.key === 'a')) {
    e.preventDefault()
  }
}
function keepEnd() {
  const el = input.value
  if (el) requestAnimationFrame(() => el.setSelectionRange(el.value.length, el.value.length))
}
function noPaste(e: Event) {
  e.preventDefault()
  say('붙여 넣을 수 없어요 / 필사는 직접 쳐 주세요.')
}
</script>

<template>
  <div class="try" data-md="(움직여 보기) 위키 페이지에서 예시 문장을 직접 쳐 보며 LOG-702–710을 확인할 수 있어요. 규칙은 이 페이지의 글이 기준이에요.">
    <div class="try-head">
      <b>움직여 보기</b>
      <span>규칙 확인용이에요. 화면 모양·색·모션은 디자인에서 정해요.</span>
    </div>

    <div class="try-pick" role="tablist" aria-label="예시 문장">
      <button
        v-for="(s, i) in SENTENCES"
        :key="i"
        type="button"
        role="tab"
        :aria-selected="i === idx"
        :class="{ on: i === idx, done: done[i] }"
        @click="pick(i)"
      >
        문장 {{ i + 1 }}<span v-if="done[i]" aria-label="씀"> ✓</span>
      </button>
    </div>

    <p class="try-src"><small>원문</small>{{ src }}</p>
    <p v-if="showKey" class="try-src"><small>칠 글</small><code>{{ goal }}</code> ({{ goal.length }}칸)</p>

    <div class="try-line" :class="{ shake: shaking }" aria-hidden="true" @click="input?.focus()">
      <span v-for="(c, i) in cells" :key="i" :class="['c', c.st, { sp: c.ch === ' ' }]">{{ c.ch === ' ' ? ' ' : c.ch }}</span>
    </div>
    <input
      ref="input"
      class="try-input"
      type="text"
      aria-label="위 문장을 쳐 보세요"
      placeholder="여기에 위 문장을 쳐 보세요"
      autocomplete="off"
      autocorrect="off"
      autocapitalize="off"
      spellcheck="false"
      @input="onInput"
      @beforeinput="onBeforeInput"
      @compositionstart="onCompStart"
      @compositionend="onCompEnd"
      @keydown="onKeydown"
      @click="keepEnd"
      @select="keepEnd"
      @paste="noPaste"
      @drop="noPaste"
    />
    <p v-if="hanEng" class="try-hint">한/영 키를 확인해 주세요</p>

    <div class="try-foot">
      <span v-if="accuracy">정확도 <b>{{ accuracy.pct }}%</b> · 처음에 맞은 칸 {{ accuracy.ok }} / {{ accuracy.n }} (<a :href="ruleHref('LOG-710')">LOG-710</a>)</span>
      <span v-else>정확도는 칸마다 처음 친 글자로 세요 (<a :href="ruleHref('LOG-710')">LOG-710</a>)</span>
      <span class="try-btns">
        <button type="button" @click="showKey = !showKey">{{ showKey ? '칠 글 숨기기' : '칠 글 보기' }}</button>
        <button type="button" @click="pick(idx)">다시 치기</button>
      </span>
    </div>

    <ol v-if="log.length" class="try-log" aria-live="polite">
      <li v-for="(l, i) in log" :key="l.text + i" :class="{ now: i === 0 }">
        {{ l.text }}<template v-if="l.code"> · <a :href="ruleHref(l.code)">{{ l.code }}</a></template>
      </li>
    </ol>
    <p v-else class="try-legend">
      <span class="c ok">맞음</span><span class="c bad">틀림</span><span class="c comp">조합 중</span><span class="c yet">아직</span><span class="c over">넘침</span>
    </p>
  </div>
</template>

<style scoped>
.try { margin: 20px 0; padding: 18px 20px; border: 1px dashed var(--line-strong); border-radius: 12px; background: var(--bg-soft); }
.try-head { display: flex; flex-wrap: wrap; align-items: baseline; gap: 4px 10px; margin-bottom: 12px; }
.try-head b { font-size: 15px; }
.try-head span { font-size: 13px; color: var(--fg-3); }
.try-pick { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 12px; }
.try-pick button { padding: 4px 12px; border: 1px solid var(--line-strong); border-radius: 999px; background: var(--bg); color: var(--fg-2); font-size: 13px; cursor: pointer; }
.try-pick button.on { background: var(--ink); border-color: var(--ink); color: var(--ink-fg); }
.try-src { margin: 0 0 6px; font-size: 14px; color: var(--fg-2); }
.try-src small { display: inline-block; min-width: 40px; margin-right: 6px; color: var(--fg-3); font-size: 12px; }
.try-line { margin: 12px 0 8px; padding: 14px 16px; border: 1px solid var(--line); border-radius: 10px; background: var(--bg); font-size: 20px; line-height: 1.7; white-space: pre-wrap; word-break: break-all; cursor: text; }
.c.ok { color: var(--fg); }
.c.yet { color: var(--fg-3); }
.c.bad { color: var(--red); text-decoration: underline 2px var(--red); text-underline-offset: 4px; }
.c.bad.sp { background: var(--red-soft); text-decoration: none; }
.c.comp { text-decoration: underline 2px var(--fg); text-underline-offset: 4px; }
.c.over { color: var(--red); background: var(--red-soft); }
.try-input { width: 100%; box-sizing: border-box; padding: 10px 12px; border: 1px solid var(--line-strong); border-radius: 8px; background: var(--bg); color: var(--fg); font: inherit; font-size: 16px; }
.try-input:focus { outline: 2px solid var(--fg); outline-offset: 1px; }
.try-hint { margin: 6px 0 0; font-size: 13px; color: var(--fg-2); }
.try-foot { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 8px; margin-top: 10px; font-size: 13px; color: var(--fg-2); }
.try-btns { display: flex; gap: 6px; }
.try-btns button { padding: 3px 10px; border: 1px solid var(--line-strong); border-radius: 6px; background: var(--bg); color: var(--fg-2); font-size: 12.5px; cursor: pointer; }
.try-log { margin: 10px 0 0; padding: 10px 0 0; border-top: 1px solid var(--line); list-style: none; display: grid; gap: 2px; font-size: 13px; color: var(--fg-3); }
.try-log li.now { color: var(--fg); }
.try-legend { display: flex; flex-wrap: wrap; gap: 12px; margin: 10px 0 0; font-size: 13px; }
.shake { animation: try-shake 0.3s ease; }
@keyframes try-shake {
  20%, 60% { transform: translateX(-6px); }
  40%, 80% { transform: translateX(6px); }
}
@media (prefers-reduced-motion: reduce) {
  .shake { animation: none; outline: 2px solid var(--red); }
}
</style>
