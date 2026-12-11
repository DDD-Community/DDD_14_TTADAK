import { describe, expect, it } from 'vitest';

import {
  canInsert,
  hanEngHint,
  initSentence,
  OVERFLOW_MAX,
  sentenceAccuracy,
  sentenceStep,
  type SentenceEffect,
  type SentenceState,
} from '@/features/transcription/model/trace/sentence';

type InputOptions = { composing?: boolean; inserted?: boolean; at?: number };

function type(state: SentenceState, raw: string, options: InputOptions = {}) {
  return sentenceStep(state, {
    type: 'input',
    raw,
    composing: false,
    inserted: true,
    at: 0,
    ...options,
  });
}

function typeAll(target: string, steps: [string, InputOptions?][]) {
  let state = initSentence(target);
  let effects: SentenceEffect[] = [];
  for (const [raw, options] of steps) {
    ({ state, effects } = type(state, raw, options));
  }
  return { state, effects };
}

const TARGET = '빛을 흡수';

describe('sentenceStep 판정', () => {
  it('처음 판정은 지우고 고쳐도 바뀌지 않는다', () => {
    const { state } = typeAll(TARGET, [
      ['빛을 흡사'],
      ['빛을 흡', { inserted: false }],
      ['빛을 흡수'],
    ]);
    expect(sentenceAccuracy(state)).toEqual({ judged: 5, firstCorrect: 4, currentCorrect: 5 });
  });

  it('조합 중에 일치하면 마지막 칸을 맞음으로 적고 결과를 낸다', () => {
    const { state, effects } = typeAll(TARGET, [
      ['빛을 흡ㅅ', { composing: true }],
      ['빛을 흡수', { composing: true, at: 2000 }],
    ]);
    expect(state.status).toBe('matched');
    expect(sentenceAccuracy(state).firstCorrect).toBe(5);
    expect(effects).toEqual([
      {
        type: 'matched',
        record: { cellCount: 5, firstCorrectCount: 5, durationSec: 2, completedAt: 2000 },
      },
    ]);
  });

  it('일치한 뒤 들어온 입력은 무시한다', () => {
    const { state } = typeAll(TARGET, [['빛을 흡수']]);
    const next = type(state, '빛을 흡수x');
    expect(next.state).toBe(state);
    expect(next.effects).toEqual([]);
  });
});

describe('sentenceStep 흔들기', () => {
  it('끝 칸에 닿았는데 틀린 칸이 있으면 흔든다', () => {
    const { effects } = typeAll(TARGET, [['빛을 흡사']]);
    expect(effects).toEqual([{ type: 'shake', reason: 'endWithError' }]);
  });

  it('조합 중에는 흔들지 않고 조합이 끝나면 흔든다', () => {
    const composingStep = typeAll(TARGET, [['빛울 흡ㅅ', { composing: true }]]);
    expect(composingStep.effects).toEqual([]);
    const ended = type(composingStep.state, '빛울 흡사');
    expect(ended.effects).toEqual([{ type: 'shake', reason: 'endWithError' }]);
  });

  it('지울 때는 흔들지 않는다', () => {
    const { effects } = typeAll(TARGET, [['빛을 흡사x'], ['빛을 흡사', { inserted: false }]]);
    expect(effects).toEqual([]);
  });

  it('틀린 칸이 있는 채로 Enter를 누르면 흔든다', () => {
    const { state } = typeAll(TARGET, [['빛울']]);
    expect(sentenceStep(state, { type: 'enter', at: 0 }).effects).toEqual([
      { type: 'shake', reason: 'enterWithError' },
    ]);
  });

  it('틀린 칸 없이 덜 친 채 Enter를 누르면 아무 일도 없다', () => {
    const { state } = typeAll(TARGET, [['빛을']]);
    expect(sentenceStep(state, { type: 'enter', at: 0 }).effects).toEqual([]);
  });
});

describe('넘침', () => {
  const overflowRaw = '빛' + 'a'.repeat(OVERFLOW_MAX);

  it('넘침이 10자면 더 받지 않는다', () => {
    const { state } = typeAll('빛', [[overflowRaw]]);
    expect(canInsert(state)).toBe(false);
    expect(canInsert(typeAll('빛', [['빛' + 'a'.repeat(OVERFLOW_MAX - 1)]]).state)).toBe(true);
  });

  it('막힌 글자 키는 흔든다', () => {
    const { state } = typeAll('빛', [[overflowRaw]]);
    expect(sentenceStep(state, { type: 'insertRejected', at: 0 }).effects).toEqual([
      { type: 'shake', reason: 'overflowFull' },
    ]);
  });

  it('조합으로 넘침이 10자를 넘으면 잘라 내고 흔든다', () => {
    const { state, effects } = typeAll('빛', [[overflowRaw + '가', { composing: true }]]);
    expect(state.typed).toHaveLength(1 + OVERFLOW_MAX);
    expect(effects).toEqual([{ type: 'shake', reason: 'overflowFull' }]);
  });
});

describe('hanEngHint', () => {
  it('한글 칸에 영문이 3칸 연달아 들어가면 안내한다', () => {
    expect(hanEngHint(typeAll('가나다라', [['rksk']]).state)).toBe(true);
  });

  it('2칸이면 안내하지 않는다', () => {
    expect(hanEngHint(typeAll('가나다라', [['rk']]).state)).toBe(false);
  });
});

describe('쓴 시간', () => {
  it('키 사이 간격이 30초면 세고, 30초를 넘으면 그 간격을 통째로 뺀다', () => {
    const { effects } = typeAll('가나다라', [
      ['가', { at: 0 }],
      ['가나', { at: 1_000 }],
      ['가나다', { at: 31_000 }],
      ['가나다라', { at: 61_001 }],
    ]);
    expect(effects).toEqual([
      {
        type: 'matched',
        record: { cellCount: 4, firstCorrectCount: 4, durationSec: 31, completedAt: 61_001 },
      },
    ]);
  });

  it('초는 반올림한다', () => {
    const duration = (ms: number) => {
      const { effects } = typeAll('가나', [
        ['가', { at: 0 }],
        ['가나', { at: ms }],
      ]);
      const matched = effects[0];
      return matched.type === 'matched' ? matched.record.durationSec : null;
    };
    expect(duration(1_499)).toBe(1);
    expect(duration(1_500)).toBe(2);
  });
});
