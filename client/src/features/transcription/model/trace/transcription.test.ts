import { describe, expect, it } from 'vitest';

import {
  initTranscription,
  progressPercent,
  transcriptionAccuracy,
  transcriptionStep,
  type TranscriptionAction,
  type TranscriptionEffect,
  type TranscriptionSentence,
  type TranscriptionState,
} from '@/features/transcription/model/trace/transcription';

function s(
  seq: number,
  text: string,
  written = false,
  extra: Partial<TranscriptionSentence> = {},
): TranscriptionSentence {
  return { sentenceId: seq * 10, seq, paragraphSeq: 1, text, written, ...extra };
}

function input(raw: string): TranscriptionAction {
  return { type: 'input', raw, composing: false, inserted: true, at: 0 };
}

function run(state: TranscriptionState, actions: TranscriptionAction[]) {
  let effects: TranscriptionEffect[] = [];
  for (const action of actions) {
    ({ state, effects } = transcriptionStep(state, action));
  }
  return { state, effects };
}

describe('initTranscription 여는 문장', () => {
  it('lastOpenedSeq 문장이 안 씀이면 그 문장을 연다', () => {
    expect(initTranscription([s(1, '가'), s(2, '나'), s(3, '다')], 2).openedSeq).toBe(2);
  });

  it('lastOpenedSeq 문장이 씀이면 그 뒤 첫 안 씀을 연다', () => {
    expect(initTranscription([s(1, '가'), s(2, '나', true), s(3, '다')], 2).openedSeq).toBe(3);
  });

  it('뒤에 안 씀이 없으면 앞에서부터 첫 안 씀을 연다', () => {
    expect(initTranscription([s(1, '가'), s(2, '나'), s(3, '다', true)], 3).openedSeq).toBe(1);
  });

  it('lastOpenedSeq가 0이면 첫 안 씀을 연다', () => {
    expect(initTranscription([s(1, '가', true), s(2, '나')], 0).openedSeq).toBe(2);
  });

  it('lastOpenedSeq가 목록에 없으면 첫 안 씀을 연다', () => {
    expect(initTranscription([s(1, '가', true), s(2, '나')], 99).openedSeq).toBe(2);
  });

  it('모두 씀이면 첫 칠 문장을 연다', () => {
    const state = initTranscription([s(1, '光合成'), s(2, '나', true), s(3, '다', true)], 0);
    expect(state.openedSeq).toBe(2);
    expect(state.current?.target).toBe('나');
  });

  it('칠 문장이 없는 판은 연 문장이 없고 어떤 액션도 무시한다', () => {
    const state = initTranscription([s(1, '光合成'), s(2, '葉綠體')], 0);
    expect(state.openedSeq).toBe(0);
    expect(state.current).toBeNull();
    for (const action of [
      input('가'),
      { type: 'next' } as const,
      { type: 'goTo', seq: 1 } as const,
    ]) {
      const result = transcriptionStep(state, action);
      expect(result.state).toBe(state);
      expect(result.effects).toEqual([]);
    }
  });
});

describe('transcriptionStep 일치', () => {
  it('일치하면 씀으로 하고 다음 문장을 빈 상태로 연다', () => {
    const { state, effects } = run(initTranscription([s(1, '가'), s(2, '나'), s(3, '다')], 0), [
      input('가'),
    ]);
    expect(effects).toContainEqual(
      expect.objectContaining({ type: 'matched', sentenceId: 10, wasWritten: false }),
    );
    expect(effects).toContainEqual({ type: 'opened', seq: 2 });
    expect(state.openedSeq).toBe(2);
    expect(state.current?.typed).toBe('');
    expect(state.sentences[0].written).toBe(true);
  });

  it('이미 씀인 문장을 다시 맞히면 wasWritten이 true다', () => {
    const start = initTranscription([s(1, '가', true), s(2, '나')], 0);
    const { effects } = run(start, [{ type: 'goTo', seq: 1 }, input('가')]);
    expect(effects).toContainEqual(
      expect.objectContaining({ type: 'matched', sentenceId: 10, wasWritten: true }),
    );
  });

  it('마지막 안 쓴 문장을 맞히면 completed를 한 번 낸다', () => {
    const first = run(initTranscription([s(1, '가'), s(2, '나', true)], 0), [input('가')]);
    expect(first.effects).toContainEqual({ type: 'completed' });
    const again = run(first.state, [input('나')]);
    expect(again.effects).not.toContainEqual({ type: 'completed' });
  });

  it('흔들기 이펙트에 sentenceId를 붙인다', () => {
    const { effects } = run(initTranscription([s(1, '가'), s(2, '나')], 0), [input('각')]);
    expect(effects).toEqual([{ type: 'shake', reason: 'endWithError', sentenceId: 10 }]);
  });
});

describe('transcriptionStep 이동', () => {
  const sentences = [s(1, '가'), s(2, '나'), s(3, '다', true)];

  it('마지막 문장에서 next를 누르면 안 쓴 문장 수를 알리고 그대로 둔다', () => {
    const { state, effects } = run(initTranscription(sentences, 0), [
      { type: 'goTo', seq: 3 },
      { type: 'next' },
    ]);
    expect(effects).toEqual([{ type: 'reachedEnd', remaining: 2 }]);
    expect(state.openedSeq).toBe(3);
  });

  it('마지막 문장을 다시 맞히면 결과와 함께 안 쓴 문장 수를 알린다', () => {
    const { state, effects } = run(initTranscription(sentences, 0), [
      { type: 'goTo', seq: 3 },
      input('다'),
    ]);
    expect(effects).toContainEqual(
      expect.objectContaining({ type: 'matched', sentenceId: 30, wasWritten: true }),
    );
    expect(effects).toContainEqual({ type: 'reachedEnd', remaining: 2 });
    expect(state.openedSeq).toBe(3);
  });

  it('prev는 앞 문장을 열고, 첫 문장이면 아무 일도 없다', () => {
    const atSecond = run(initTranscription(sentences, 2), [{ type: 'prev' }]);
    expect(atSecond.state.openedSeq).toBe(1);
    expect(atSecond.effects).toEqual([{ type: 'opened', seq: 1 }]);
    const atFirst = transcriptionStep(atSecond.state, { type: 'prev' });
    expect(atFirst.state).toBe(atSecond.state);
    expect(atFirst.effects).toEqual([]);
  });

  it('goTo는 그 문장을 열고, 칠 글이 빈 문장이나 없는 seq면 아무 일도 없다', () => {
    const start = initTranscription([s(1, '가'), s(2, '光合成'), s(3, '다')], 0);
    const moved = transcriptionStep(start, { type: 'goTo', seq: 3 });
    expect(moved.state.openedSeq).toBe(3);
    expect(moved.effects).toEqual([{ type: 'opened', seq: 3 }]);
    for (const seq of [2, 99]) {
      const result = transcriptionStep(start, { type: 'goTo', seq });
      expect(result.state).toBe(start);
      expect(result.effects).toEqual([]);
    }
  });

  it('next는 칠 글이 빈 문장을 건너뛴다', () => {
    const start = initTranscription([s(1, '가'), s(2, '光合成'), s(3, '다')], 0);
    expect(start.sentences[1].written).toBe(true);
    expect(transcriptionStep(start, { type: 'next' }).state.openedSeq).toBe(3);
  });

  it('이동은 씀을 바꾸지 않는다', () => {
    const { state } = run(initTranscription(sentences, 0), [{ type: 'next' }]);
    expect(state.sentences[0].written).toBe(false);
  });
});

describe('transcriptionAccuracy', () => {
  const sentences = [s(1, '가'), s(2, '나'), s(3, '다라')];

  it('처음 판정 기준으로 판 전체를 센다', () => {
    const { state } = run(initTranscription(sentences, 0), [input('각'), input('가'), input('나')]);
    expect(transcriptionAccuracy(state, 'first')).toBe(50);
  });

  it('같은 문장을 다시 치면 그 문장의 조각을 덮어써 두 번 세지 않는다', () => {
    const { state } = run(initTranscription(sentences, 0), [
      input('각'),
      input('가'),
      input('나'),
      { type: 'goTo', seq: 1 },
      input('가'),
    ]);
    expect(transcriptionAccuracy(state, 'first')).toBe(100);
  });

  it('끝내지 않고 떠난 문장의 판정 칸도 남긴다', () => {
    const { state } = run(initTranscription(sentences, 3), [input('다'), { type: 'prev' }]);
    expect(state.accuracy[30]?.judged).toBe(1);
  });

  it('앞 방문의 정확도 조각을 미리 채운다', () => {
    const state = initTranscription(
      [
        s(1, '가', true, { accuracy: { judged: 4, firstCorrect: 2, currentCorrect: 4 } }),
        s(2, '나'),
      ],
      0,
    );
    expect(transcriptionAccuracy(state, 'first')).toBe(50);
  });
});

describe('progressPercent', () => {
  const percent = (sentences: TranscriptionSentence[]) =>
    progressPercent(initTranscription(sentences, 0));

  it('씀인 칠 글 길이 합을 칠 글 길이 합으로 나눠 내림한다', () => {
    expect(percent([s(1, '가나', true), s(2, '다라마'), s(3, '바사아자차')])).toBe(20);
  });

  it('하나라도 썼으면 1% 이상이다', () => {
    expect(percent([s(1, '가나', true), s(2, '가'.repeat(303))])).toBe(1);
  });

  it('다 썼을 때만 100%다', () => {
    expect(percent([s(1, '가'.repeat(999), true), s(2, '나')])).toBe(99);
  });

  it('칠 문장이 없는 판은 100%다', () => {
    expect(percent([s(1, '光合成')])).toBe(100);
  });
});
