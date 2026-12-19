import { describe, expect, it } from 'vitest';

import { compareRecall, compareSentence } from '@/features/transcription/model/recall/compare';

const kinds = (tokens: { text: string; kind: string }[]) =>
  tokens.map(({ text, kind }) => `${text}:${kind}`);

describe('compareSentence', () => {
  it('같은 글은 모두 같음이고 다른 어절이 없다', () => {
    const result = compareSentence('기억은 세 단계를 거친다.', '기억은 세 단계를 거친다.');
    expect(result.original.every((token) => token.kind === 'same')).toBe(true);
    expect(result.notes).toEqual([]);
  });

  it('부호·대소문자만 다르면 표기 다름이고 세지 않는다', () => {
    const result = compareSentence('DNA는 이동하고, 끝난다.', 'dna는 이동하고 끝난다');
    expect(kinds(result.original)).toEqual(['DNA는:form', '이동하고,:form', '끝난다.:form']);
    expect(result.notes).toEqual([]);
  });

  it('붙여 쓰거나 띄어 쓰기만 다르면 띄어쓰기 다름이고 세지 않는다', () => {
    const joined = compareSentence(
      '명반응은 틸라코이드 막에서 일어난다',
      '명반응은 틸라코이드막에서 일어난다',
    );
    expect(kinds(joined.original)).toEqual([
      '명반응은:same',
      '틸라코이드:spacing',
      '막에서:spacing',
      '일어난다:same',
    ]);
    expect(kinds(joined.written)).toEqual([
      '명반응은:same',
      '틸라코이드막에서:spacing',
      '일어난다:same',
    ]);

    const split = compareSentence('단기기억은 사라진다', '단기 기억은 사라진다');
    expect(kinds(split.original)).toEqual(['단기기억은:spacing', '사라진다:same']);
    expect(split.notes).toEqual([]);
  });

  it('다른 어절은 내가 쓴 → 원문 짝으로, 빠뜨린 어절은 짝 없이 노트에 남고, 더한 어절은 세지 않는다', () => {
    const result = compareSentence(
      '광계 Ⅱ가 빛을 흡수하면 들뜬 전자가 이동한다',
      '광계 I가 빛을 받으면 전자가 이동한다 빨리',
    );
    expect(kinds(result.original)).toEqual([
      '광계:same',
      'Ⅱ가:diff',
      '빛을:same',
      '흡수하면:diff',
      '들뜬:missing',
      '전자가:same',
      '이동한다:same',
    ]);
    expect(result.written.at(-1)).toEqual({ text: '빨리', kind: 'extra' });
    expect(result.notes).toEqual([
      { written: 'I가', original: 'Ⅱ가' },
      { written: '받으면', original: '흡수하면' },
      { written: null, original: '들뜬' },
    ]);
  });

  it('앞에서 한 어절을 빠뜨려도 뒤 어절이 밀려 틀리지 않는다', () => {
    const result = compareSentence(
      '되뇌지 않으면 단기 기억은 금방 사라진다.',
      '않으면 단기 기억은 금방 사라진다.',
    );
    expect(result.notes).toEqual([{ written: null, original: '되뇌지' }]);
  });

  it('비슷한 어절은 다름으로 짝을 짓는다(빠짐+더함보다 싸다)', () => {
    const result = compareSentence('기억은 상실의 단계', '기억은 상실 단계');
    expect(result.notes).toEqual([{ written: '상실', original: '상실의' }]);
  });

  it('비운 문장은 안 쓴 문장이다', () => {
    const result = compareSentence('기억은 사라진다.', '  ');
    expect(result.skipped).toBe(true);
    expect(result.original.every((token) => token.kind === 'missing')).toBe(true);
  });
});

describe('compareRecall', () => {
  it('다른 어절 수는 쓴 문장의 다름·빠짐만, 안 쓴 문장은 따로 센다', () => {
    const result = compareRecall([
      {
        text: '기억은 부호화, 저장, 인출의 세 단계를 거친다.',
        written: '기억은 부호화, 저장, 상실의 세 단계를 거친다.',
      },
      { text: '되뇌지 않으면 사라진다.', written: '' },
      { text: '꺼낼 실마리가 없다.', written: '꺼낼 단서가 없다' },
    ]);
    expect(result.wrongCount).toBe(2);
    expect(result.skippedCount).toBe(1);
    expect(result.notes).toEqual([
      { written: '상실의', original: '인출의' },
      { written: '단서가', original: '실마리가' },
    ]);
  });
});
