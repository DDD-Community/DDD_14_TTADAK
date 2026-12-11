import type { SentenceAccuracy } from '@/features/transcription/model/trace/accuracy';
import { type Cell, isMatch, judge } from '@/features/transcription/model/trace/judge';
import { normalizeTyped } from '@/features/transcription/model/trace/target';

/** 칠 글보다 더 받을 수 있는 글자 수(LOG-705) */
export const OVERFLOW_MAX = 10;
/** 이보다 긴 키 사이 간격은 쓴 시간에서 뺀다(LOG-911) */
const IDLE_GAP_MS = 30_000;
/** 한/영 안내를 띄우는 연속 칸 수(LOG-708) */
const HAN_ENG_RUN = 3;

export type SentenceState = {
  target: string;
  /** `normalizeTyped` 결과 */
  typed: string;
  composing: boolean;
  cells: Cell[];
  /** 칸별 처음 판정. 한 번 들어가면 바뀌지 않는다(LOG-710) */
  firstJudged: ReadonlyMap<number, boolean>;
  /** 첫 키 시각. 서버 StudyRecord.startedAt(판 시작 시각)과 다르다 */
  firstKeyAt: number | null;
  lastKeyAt: number | null;
  /** 30초 넘는 간격을 뺀 쓴 시간(LOG-911) */
  activeMs: number;
  status: 'typing' | 'matched';
};

export type SentenceAction =
  | { type: 'input'; raw: string; composing: boolean; inserted: boolean; at: number }
  | { type: 'enter'; at: number }
  | { type: 'insertRejected'; at: number };

export type ShakeReason = 'endWithError' | 'enterWithError' | 'overflowFull';

/** 서버 문장 기록(SentenceRecord)의 값. `sentenceId`는 판 step이 붙인다 */
export type SentenceRecordValues = {
  durationSec: number;
  cellCount: number;
  firstCorrectCount: number;
  /** 일치한 시각(ms). 보낼 때 서버 형식으로 바꾼다 */
  completedAt: number;
};

export type SentenceEffect =
  { type: 'shake'; reason: ShakeReason } | { type: 'matched'; record: SentenceRecordValues };

type StepResult = { state: SentenceState; effects: SentenceEffect[] };

export function initSentence(target: string): SentenceState {
  return {
    target,
    typed: '',
    composing: false,
    cells: judge(target, '', false),
    firstJudged: new Map(),
    firstKeyAt: null,
    lastKeyAt: null,
    activeMs: 0,
    status: 'typing',
  };
}

const hasError = (cells: Cell[]) => cells.some((c) => c.status === 'bad' || c.status === 'over');
const countTrue = (map: ReadonlyMap<number, boolean>) => [...map.values()].filter(Boolean).length;

function trackTime(state: SentenceState, at: number) {
  if (state.lastKeyAt === null) return { firstKeyAt: at, lastKeyAt: at, activeMs: 0 };
  const gap = at - state.lastKeyAt;
  return {
    firstKeyAt: state.firstKeyAt,
    lastKeyAt: at,
    activeMs: gap > IDLE_GAP_MS ? state.activeMs : state.activeMs + gap,
  };
}

function recordFirstJudged(
  previous: ReadonlyMap<number, boolean>,
  target: string,
  typed: string,
  composing: boolean,
  matched: boolean,
): ReadonlyMap<number, boolean> {
  const judgedUntil = Math.min(target.length, typed.length);
  // 조합 중에 일치하면(LOG-707) 조합 중인 칸도 맞음으로 적어야 틀린 적 없는 문장이 100%가 된다
  const composingIndex = composing && !matched ? typed.length - 1 : -1;
  let next: Map<number, boolean> | null = null;
  for (let index = 0; index < judgedUntil; index++) {
    if (index === composingIndex || previous.has(index)) continue;
    next ??= new Map(previous);
    next.set(index, typed[index] === target[index]);
  }
  return next ?? previous;
}

function handleInput(
  state: SentenceState,
  action: Extract<SentenceAction, { type: 'input' }>,
): StepResult {
  const { target } = state;
  const normalized = normalizeTyped(action.raw);
  const maxLength = target.length + OVERFLOW_MAX;
  // 한글 조합 입력은 beforeinput에서 막을 수 없어 넘침이 최대를 넘어 들어올 수 있다
  const clipped = normalized.length > maxLength;
  const typed = clipped ? normalized.slice(0, maxLength) : normalized;
  const matched = isMatch(target, typed);
  const composing = matched ? false : action.composing;
  const cells = judge(target, typed, composing);
  const next: SentenceState = {
    ...state,
    ...trackTime(state, action.at),
    typed,
    composing,
    cells,
    firstJudged: recordFirstJudged(state.firstJudged, target, typed, action.composing, matched),
    status: matched ? 'matched' : 'typing',
  };

  if (matched) {
    const record: SentenceRecordValues = {
      durationSec: Math.round(next.activeMs / 1000),
      cellCount: target.length,
      firstCorrectCount: countTrue(next.firstJudged),
      completedAt: action.at,
    };
    return { state: next, effects: [{ type: 'matched', record }] };
  }
  if (clipped) return { state: next, effects: [{ type: 'shake', reason: 'overflowFull' }] };
  const reachedEnd = typed.length >= target.length;
  if (action.inserted && !composing && reachedEnd && hasError(cells)) {
    return { state: next, effects: [{ type: 'shake', reason: 'endWithError' }] };
  }
  return { state: next, effects: [] };
}

export function sentenceStep(state: SentenceState, action: SentenceAction): StepResult {
  if (state.status === 'matched') return { state, effects: [] };
  if (action.type === 'input') return handleInput(state, action);
  if (action.type === 'enter') {
    return {
      state,
      effects: hasError(state.cells) ? [{ type: 'shake', reason: 'enterWithError' }] : [],
    };
  }
  return { state, effects: [{ type: 'shake', reason: 'overflowFull' }] };
}

/** 넘침이 최대보다 적어 글자를 더 받을 수 있는지. 입력 칸이 beforeinput에서 막을지 정할 때 쓴다 */
export function canInsert(state: SentenceState): boolean {
  return state.typed.length - state.target.length < OVERFLOW_MAX;
}

const isKorean = (char: string) => /[가-힣ㄱ-ㅣ]/.test(char);
const isLatin = (char: string) => /[A-Za-z]/.test(char);

/** 한글 칸에 영문이(또는 반대로) 조합 중이 아닌 칸으로 3칸 연달아 들어갔는지(LOG-708) */
export function hanEngHint(state: SentenceState): boolean {
  let run = 0;
  for (const cell of state.cells) {
    if (cell.status === 'comp') break;
    if (cell.status !== 'bad') {
      run = 0;
      continue;
    }
    const expected = state.target[cell.index];
    const swapped =
      (isKorean(expected) && isLatin(cell.char)) || (isLatin(expected) && isKorean(cell.char));
    run = swapped ? run + 1 : 0;
    if (run >= HAN_ENG_RUN) return true;
  }
  return false;
}

export function sentenceAccuracy(state: SentenceState): SentenceAccuracy {
  const currentCorrect = state.cells.filter(
    (cell) => cell.index < state.target.length && cell.status === 'ok',
  ).length;
  return {
    judged: state.firstJudged.size,
    firstCorrect: countTrue(state.firstJudged),
    currentCorrect,
  };
}
