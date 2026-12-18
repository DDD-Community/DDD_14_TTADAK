import {
  combineAccuracy,
  type SentenceAccuracy,
} from '@/features/transcription/model/trace/accuracy';
import {
  initSentence,
  type SentenceAction,
  type SentenceEffect,
  sentenceAccuracy,
  type SentenceRecordValues,
  type SentenceState,
  sentenceStep,
} from '@/features/transcription/model/trace/sentence';
import type { SourceBlank } from '@/features/transcription/model/blank/blankCells';
import { toTarget } from '@/features/transcription/model/trace/target';

/** 서버 문장(Sentence)에 이 판에서의 씀 여부를 더한 입력 */
export type TranscriptionSentence = {
  sentenceId: number;
  /** 회차 안 차례, 1부터 */
  seq: number;
  /** 화면이 문단 단위로 묶을 때 쓴다. 로직은 해석하지 않는다 */
  paragraphSeq: number;
  text: string;
  /** 이 판에 문장 기록이 있으면 true */
  written: boolean;
  /** 앞 방문의 문장 기록으로 만든 정확도 조각(씀인 문장만). 지금은 API가 없어 비워 둔다 */
  accuracy?: SentenceAccuracy;
  /** 빈칸 필사에서 가릴 원문 자리. 판정·진행은 보지 않고 화면만 쓴다. 따라 쓰기는 없다 */
  blanks?: SourceBlank[];
};

export type TranscriptionState = {
  sentences: (TranscriptionSentence & { target: string })[];
  /** 지금 연 문장의 seq. 칠 문장이 없으면 0(서버 lastOpenedSeq와 같은 규칙) */
  openedSeq: number;
  /** 칠 문장이 없으면 null */
  current: SentenceState | null;
  /** 씀이 된 문장의 sentenceId별 정확도 조각. 처음 결과를 남기고 덮어쓰지 않는다(LOG-710) */
  accuracy: Record<number, SentenceAccuracy>;
};

export type TranscriptionAction =
  SentenceAction | { type: 'goTo'; seq: number } | { type: 'prev' } | { type: 'next' };

export type TranscriptionEffect =
  | (Exclude<SentenceEffect, { type: 'matched' }> & { sentenceId: number })
  | {
      type: 'matched';
      sentenceId: number;
      record: SentenceRecordValues;
      /** 일치 전에 이미 씀이었는지. 보내는 쪽이 넣을지 고른다(LOG-913) */
      wasWritten: boolean;
    }
  /** lastOpenedSeq 저장용(LOG-906) */
  | { type: 'opened'; seq: number }
  /** 칠 문장이 모두 씀이 됨(LOG-903·904) */
  | { type: 'completed' }
  /** 끝을 넘겼는데 안 쓴 문장이 남음(LOG-904) */
  | { type: 'reachedEnd'; remaining: number };

type StepResult = { state: TranscriptionState; effects: TranscriptionEffect[] };
type Sentence = TranscriptionState['sentences'][number];

const isTypable = (sentence: Sentence) => sentence.target !== '';
const countUnwritten = (sentences: Sentence[]) =>
  sentences.filter((sentence) => !sentence.written).length;

// 시작 위치(LOG-906)
function startSeq(sentences: Sentence[], lastOpenedSeq: number): number {
  const typable = sentences.filter(isTypable);
  if (typable.length === 0) return 0;
  const firstUnwritten = typable.find((sentence) => !sentence.written);
  const last = typable.find((sentence) => sentence.seq === lastOpenedSeq);
  if (last && !last.written) return last.seq;
  if (last) {
    const after = typable.find((sentence) => sentence.seq > last.seq && !sentence.written);
    if (after) return after.seq;
  }
  return (firstUnwritten ?? typable[0]).seq;
}

export function initTranscription(
  input: TranscriptionSentence[],
  lastOpenedSeq: number,
): TranscriptionState {
  const sentences = input.map((sentence) => {
    const target = toTarget(sentence.text);
    // 칠 것이 없는 문장은 씀으로 두어 진행률과 완료에서 뺀다
    return { ...sentence, target, written: sentence.written || target === '' };
  });
  const accuracy: Record<number, SentenceAccuracy> = {};
  for (const sentence of sentences) {
    // 안 씀 문장의 조각은 받지 않는다. 그 문장을 칠 때 지금 조각과 두 번 세게 된다
    if (sentence.written && sentence.accuracy) accuracy[sentence.sentenceId] = sentence.accuracy;
  }
  const openedSeq = startSeq(sentences, lastOpenedSeq);
  const opened = sentences.find((sentence) => sentence.seq === openedSeq);
  return {
    sentences,
    openedSeq,
    current: opened ? initSentence(opened.target) : null,
    accuracy,
  };
}

function openedSentence(state: TranscriptionState): Sentence | undefined {
  return state.sentences.find((sentence) => sentence.seq === state.openedSeq);
}

function open(state: TranscriptionState, sentences: Sentence[], seq: number): StepResult {
  const target = sentences.find((sentence) => sentence.seq === seq);
  if (!target) return { state, effects: [] };
  return {
    state: {
      ...state,
      sentences,
      openedSeq: seq,
      current: initSentence(target.target),
    },
    effects: [{ type: 'opened', seq }],
  };
}

function neighbor(state: TranscriptionState, direction: 1 | -1): Sentence | undefined {
  const typable = state.sentences.filter(isTypable);
  const index = typable.findIndex((sentence) => sentence.seq === state.openedSeq);
  return typable[index + direction];
}

function forward(state: TranscriptionState, sentences: Sentence[]): StepResult {
  const next = neighbor(state, 1);
  if (next) return open(state, sentences, next.seq);
  const remaining = countUnwritten(sentences);
  return {
    state: { ...state, sentences },
    effects: remaining > 0 ? [{ type: 'reachedEnd', remaining }] : [],
  };
}

function handleSentenceAction(state: TranscriptionState, action: SentenceAction): StepResult {
  const opened = openedSentence(state);
  if (!opened || !state.current) return { state, effects: [] };
  const result = sentenceStep(state.current, action);
  const stepped = { ...state, current: result.state };
  const effects: TranscriptionEffect[] = [];
  let matched: Extract<SentenceEffect, { type: 'matched' }> | undefined;
  for (const effect of result.effects) {
    if (effect.type === 'matched') matched = effect;
    else effects.push({ ...effect, sentenceId: opened.sentenceId });
  }
  if (!matched) return { state: stepped, effects };

  const sentences = state.sentences.map((sentence) =>
    sentence.seq === opened.seq ? { ...sentence, written: true } : sentence,
  );
  effects.push({
    type: 'matched',
    sentenceId: opened.sentenceId,
    record: matched.record,
    wasWritten: opened.written,
  });
  if (!opened.written && countUnwritten(sentences) === 0) effects.push({ type: 'completed' });
  // 처음 씀이 될 때만 조각을 적는다. 다시 친 결과는 처음 결과를 바꾸지 않는다(LOG-710)
  const finished = opened.written
    ? stepped
    : {
        ...stepped,
        accuracy: { ...stepped.accuracy, [opened.sentenceId]: sentenceAccuracy(result.state) },
      };
  // 같은 처리 안에서 다음 문장을 연다. 넘어가는 모션 중에 친 키는 다음 문장의 입력이다(LOG-707)
  const moved = forward(finished, sentences);
  return { state: moved.state, effects: [...effects, ...moved.effects] };
}

export function transcriptionStep(
  state: TranscriptionState,
  action: TranscriptionAction,
): StepResult {
  if (!state.current) return { state, effects: [] };
  if (action.type === 'next') return forward(state, state.sentences);
  if (action.type === 'prev') {
    const previous = neighbor(state, -1);
    return previous ? open(state, state.sentences, previous.seq) : { state, effects: [] };
  }
  if (action.type === 'goTo') {
    const target = state.sentences.find((sentence) => sentence.seq === action.seq);
    return target && isTypable(target)
      ? open(state, state.sentences, action.seq)
      : { state, effects: [] };
  }
  return handleSentenceAction(state, action);
}

/** 안 쓴 칠 문장 수(LOG-904의 n). 칠 글이 없는 문장은 씀으로 두어 세지 않는다 */
export function remainingCount(state: TranscriptionState): number {
  return countUnwritten(state.sentences);
}

/**
 * 쓴 글자 수(TRN-15). 씀인 문장의 칠 글 칸 수 합이다. 서버 판은 서버가 같은 값을 주고,
 * 서버에 남기지 않는 샘플 체험은 이 값을 쓴다
 */
export function writtenCellCount(state: TranscriptionState): number {
  return state.sentences.reduce(
    (sum, sentence) => sum + (sentence.written ? sentence.target.length : 0),
    0,
  );
}

/** 단계 진행률(LOG-902). 하나라도 썼으면 1% 이상, 다 썼을 때만 100%다 */
export function progressPercent(state: TranscriptionState): number {
  let total = 0;
  let written = 0;
  for (const sentence of state.sentences) {
    total += sentence.target.length;
    if (sentence.written) written += sentence.target.length;
  }
  if (written === total) return 100;
  const percent = Math.floor((written * 100) / total);
  return written > 0 ? Math.max(1, percent) : 0;
}

/**
 * 판 정확도(LOG-710). 씀이 된 문장의 처음 결과와, 아직 씀이 아닌 지금 문장을 합친다.
 * 마치지 않고 떠난 문장은 넣지 않고, 이미 씀인 문장을 다시 치는 동안에는 처음 결과만 센다.
 */
export function transcriptionAccuracy(state: TranscriptionState): number | null {
  const parts = Object.values(state.accuracy);
  const opened = openedSentence(state);
  if (opened && !opened.written && state.current) parts.push(sentenceAccuracy(state.current));
  return combineAccuracy(parts);
}
