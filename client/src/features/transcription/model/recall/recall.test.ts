import { describe, expect, it } from 'vitest';

import {
  createRecallState,
  PEEK_LIMIT,
  recallCharCount,
  recallPercent,
  recallReducer,
  type RecallSentence,
} from '@/features/transcription/model/recall/recall';

const sentences: RecallSentence[] = [
  { sentenceId: 11, seq: 1, paragraphSeq: 1, text: '가나 다.' },
  { sentenceId: 12, seq: 2, paragraphSeq: 1, text: '라마.' },
  { sentenceId: 13, seq: 3, paragraphSeq: 1, text: '바사.' },
];

describe('recallReducer', () => {
  it('첫 문장을 열고 시작한다. 원문 보기는 3번이다', () => {
    const state = createRecallState(sentences);
    expect(state.openedSeq).toBe(1);
    expect(state.peeksLeft).toBe(PEEK_LIMIT);
    expect(PEEK_LIMIT).toBe(3);
  });

  it('친 글을 문장에 남기고, 한 글자라도 쓰면 씀이다(공백만은 안 씀)', () => {
    let state = recallReducer(createRecallState(sentences), { type: 'input', value: '가나' });
    expect(state.texts[1]).toBe('가나');
    expect(recallPercent(state)).toBe(33);
    state = recallReducer(state, { type: 'input', value: '   ' });
    expect(recallPercent(state)).toBe(0);
  });

  it('Enter는 다음 문장으로 가고 비우고 넘긴 문장은 안 씀으로 남는다. 마지막 문장에서는 그대로다', () => {
    let state = recallReducer(createRecallState(sentences), { type: 'next' });
    expect(state.openedSeq).toBe(2);
    expect(state.texts[1] ?? '').toBe('');
    state = recallReducer(recallReducer(state, { type: 'next' }), { type: 'next' });
    expect(state.openedSeq).toBe(3);
  });

  it('앞 문장으로 가면 쓴 글이 그대로 있다', () => {
    let state = recallReducer(createRecallState(sentences), { type: 'input', value: '가나 다.' });
    state = recallReducer(state, { type: 'next' });
    state = recallReducer(state, { type: 'goTo', seq: 1 });
    expect(state.openedSeq).toBe(1);
    expect(state.texts[1]).toBe('가나 다.');
    expect(recallReducer(state, { type: 'goTo', seq: 99 })).toBe(state);
  });

  it('원문 보기는 남은 횟수를 줄이고 본 문장을 남긴다. 다 쓰면 더 줄지 않는다', () => {
    let state = createRecallState(sentences);
    for (let index = 0; index < PEEK_LIMIT + 1; index++)
      state = recallReducer(state, { type: 'peek' });
    expect(state.peeksLeft).toBe(0);
    expect(state.peekedSeqs).toEqual([1]);
  });

  it('쓴 글자 수는 문장마다 앞뒤 공백을 빼고 센다', () => {
    let state = recallReducer(createRecallState(sentences), { type: 'input', value: ' 가나 다 ' });
    state = recallReducer(recallReducer(state, { type: 'next' }), { type: 'input', value: '라마' });
    expect(recallCharCount(state)).toBe(6);
  });
});
