import { describe, expect, it } from 'vitest';

import {
  initTranscription,
  progressPercent,
  remainingCount,
  transcriptionAccuracy,
  transcriptionStep,
  type TranscriptionAction,
  type TranscriptionEffect,
  type TranscriptionSentence,
  type TranscriptionState,
  writtenCellCount,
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

  it('씀이 된 문장들을 처음 판정으로 센다', () => {
    const { state } = run(initTranscription(sentences, 0), [input('각'), input('가'), input('나')]);
    // 가: 처음 틀림(0/1), 나: 맞음(1/1)
    expect(transcriptionAccuracy(state)).toBe(50);
  });

  it('마지막 문장을 처음 맞혀도 그 문장의 조각을 적는다', () => {
    const { state } = run(initTranscription([s(1, '가')], 0), [input('각'), input('가')]);
    expect(transcriptionAccuracy(state)).toBe(0);
  });

  it('조합 중에 맞히면 마지막 칸을 맞음으로 센다', () => {
    const { state } = run(initTranscription([s(1, '가'), s(2, '나')], 0), [
      { type: 'input', raw: '가', composing: true, inserted: true, at: 0 },
    ]);
    expect(state.openedSeq).toBe(2);
    expect(transcriptionAccuracy(state)).toBe(100);
  });

  it('안 씀 문장의 앞 방문 조각은 받지 않는다', () => {
    const state = initTranscription(
      [s(1, '가', false, { accuracy: { judged: 4, firstCorrect: 0 } }), s(2, '나')],
      0,
    );
    expect(transcriptionAccuracy(state)).toBeNull();
  });

  it('아직 씀이 아닌 지금 문장의 판정 칸을 더한다', () => {
    const { state } = run(initTranscription(sentences, 0), [input('가'), input('나'), input('따')]);
    // 가·나 맞음(2/2), 지금 문장 다라의 첫 칸 틀림(0/1)
    expect(transcriptionAccuracy(state)).toBe(66);
  });

  it('마치지 않고 떠난 문장은 넣지 않는다', () => {
    const { state } = run(initTranscription(sentences, 0), [
      input('가'),
      input('나'),
      input('따'),
      { type: 'prev' },
    ]);
    expect(state.accuracy[30]).toBeUndefined();
    expect(transcriptionAccuracy(state)).toBe(100);
  });

  it('이미 씀인 문장을 다시 쳐도 처음 결과를 쓴다', () => {
    const { state } = run(initTranscription(sentences, 0), [
      input('각'),
      input('가'),
      input('나'),
      { type: 'goTo', seq: 1 },
      input('가'),
    ]);
    expect(transcriptionAccuracy(state)).toBe(50);
  });

  it('이미 씀인 문장을 다시 치는 동안에도 값이 바뀌지 않는다', () => {
    const { state } = run(initTranscription(sentences, 0), [
      input('각'),
      input('가'),
      input('나'),
      { type: 'goTo', seq: 2 },
      input('따'),
    ]);
    expect(state.current?.cells[0].status).toBe('bad');
    expect(transcriptionAccuracy(state)).toBe(50);
  });

  it('앞 방문의 정확도 조각을 미리 채운다', () => {
    const state = initTranscription(
      [s(1, '가', true, { accuracy: { judged: 4, firstCorrect: 2 } }), s(2, '나')],
      0,
    );
    expect(transcriptionAccuracy(state)).toBe(50);
  });

  it('앞 방문에 쓴 문장을 다시 쳐서 맞혀도 미리 채운 조각을 쓴다', () => {
    const { state } = run(
      initTranscription(
        [s(1, '가', true, { accuracy: { judged: 4, firstCorrect: 2 } }), s(2, '나')],
        0,
      ),
      [{ type: 'goTo', seq: 1 }, input('가')],
    );
    expect(transcriptionAccuracy(state)).toBe(50);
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

describe('remainingCount', () => {
  it('안 쓴 칠 문장만 센다', () => {
    const state = initTranscription([s(1, '光合成'), s(2, '가', true), s(3, '나'), s(4, '다')], 0);
    expect(remainingCount(state)).toBe(2);
  });
});

describe('writtenCellCount', () => {
  it('씀인 문장의 칠 글 칸 수만 더한다', () => {
    const state = initTranscription([s(1, '가나, 다', true), s(2, '라마'), s(3, '바', true)], 0);
    expect(writtenCellCount(state)).toBe(6);
  });

  it('쓴 문장이 없으면 0이다', () => {
    expect(writtenCellCount(initTranscription([s(1, '가나')], 0))).toBe(0);
  });
});
