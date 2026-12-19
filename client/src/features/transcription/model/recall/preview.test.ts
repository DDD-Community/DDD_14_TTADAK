import { describe, expect, it } from 'vitest';

import { previewRecall } from '@/features/transcription/model/recall/preview';
import {
  isRecallWritten,
  PEEK_LIMIT,
  recallPercent,
} from '@/features/transcription/model/recall/recall';

describe('previewRecall', () => {
  it('친 글을 문장마다 넣고 지금 연 문장을 맞춘다', () => {
    const state = previewRecall({
      sectionOrder: 1,
      sectionTitle: '제목',
      keywords: [],
      sentences: [{ text: '가나.' }, { text: '다라.' }, { text: '마바.' }],
      written: ['가나.', '다'],
      openedIndex: 1,
    });

    expect(state.openedSeq).toBe(2);
    expect(state.texts).toEqual({ 1: '가나.', 2: '다' });
    expect(state.sentences.every((sentence) => sentence.paragraphSeq === 1)).toBe(true);
    expect(state.peeksLeft).toBe(PEEK_LIMIT);
    expect(isRecallWritten(state, 3)).toBe(false);
    expect(recallPercent(state)).toBe(67);
  });
});
