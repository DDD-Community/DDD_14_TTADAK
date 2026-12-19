import { describe, expect, it } from 'vitest';

import {
  previewTranscription,
  type TranscriptionPreview,
} from '@/features/transcription/model/trace/preview';
import {
  progressPercent,
  remainingCount,
  transcriptionAccuracy,
} from '@/features/transcription/model/trace/transcription';

const SENTENCES = [
  { text: '구석기 시대 사람들은 뗀석기를 쓰며 이동 생활을 하였다.' },
  { text: '신석기 시대에는 빗살무늬 토기를 만들고 농경을 시작하였다.' },
  { text: '청동기 시대에 단군왕검이 고조선을 건국하였다.' },
];

const preview = (
  cursor: { sentence: number; offset: number },
  sentences: TranscriptionPreview['sentences'] = SENTENCES,
) => previewTranscription({ sectionOrder: 1, sectionTitle: '제목', sentences, cursor });

describe('previewTranscription', () => {
  it('커서 앞 문장은 씀, 커서 문장은 앞부분만 친 채로 연다', () => {
    const state = preview({ sentence: 1, offset: '신석기 시대에는 빗살무늬 토기를'.length });

    expect(state.sentences.map((sentence) => sentence.written)).toEqual([true, false, false]);
    expect(state.openedSeq).toBe(2);
    const cells = state.current?.cells ?? [];
    const typedLength = '신석기 시대에는 빗살무늬 토기를'.length;
    expect(cells.slice(0, typedLength).every((cell) => cell.status === 'ok')).toBe(true);
    expect(cells.slice(typedLength).every((cell) => cell.status === 'yet')).toBe(true);
  });

  it('정확도·남은 문장·진행률은 예시 판에서 계산한다', () => {
    const state = preview({ sentence: 1, offset: '신석기 시대에는 빗살무늬 토기를'.length });

    expect(transcriptionAccuracy(state)).toBe(100);
    expect(remainingCount(state)).toBe(2);
    expect(progressPercent(state)).toBe(35);
  });

  it('첫 문장 맨 앞 커서는 아무것도 치지 않은 판이다', () => {
    const state = preview({ sentence: 0, offset: 0 });

    expect(state.openedSeq).toBe(1);
    expect(state.current?.cells.every((cell) => cell.status === 'yet')).toBe(true);
    expect(transcriptionAccuracy(state)).toBeNull();
  });

  it('원문에 치지 않는 글자가 있어도 커서 앞까지 맞게 친다', () => {
    const text = '엽록체(葉綠體)는 “빛”을 받아… 양분을 만든다.';
    const state = preview({ sentence: 0, offset: '엽록체(葉綠體)는 “빛”을 받아…'.length }, [
      { text },
    ]);

    const cells = state.current?.cells ?? [];
    const typed = cells.filter((cell) => cell.status !== 'yet');
    expect(typed.length).toBe('엽록체는 "빛"을 받아...'.length);
    expect(typed.every((cell) => cell.status === 'ok')).toBe(true);
  });

  it('빈칸 자리를 문장에 그대로 넘긴다', () => {
    const blanks = [{ start: 11, end: 14 }];
    const state = preview({ sentence: 0, offset: 0 }, [
      { text: SENTENCES[0].text, blanks },
      ...SENTENCES.slice(1),
    ]);

    expect(state.sentences[0].blanks).toEqual(blanks);
    expect(state.sentences[1].blanks).toBeUndefined();
  });
});
