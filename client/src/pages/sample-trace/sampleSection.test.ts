import { describe, expect, it } from 'vitest';

import { SAMPLE_SECTION } from '@/pages/sample-trace/sampleSection';

describe('SAMPLE_SECTION', () => {
  it('문장마다 차례와 id가 1부터 이어지고 3문장씩 문단으로 묶인다', () => {
    SAMPLE_SECTION.sentences.forEach((sentence, index) => {
      expect(sentence).toMatchObject({
        sentenceId: index + 1,
        seq: index + 1,
        paragraphSeq: Math.floor(index / 3) + 1,
      });
    });
  });

  it('빈칸은 문장 안의 겹치지 않는 자리이고, 문장마다 하나 이상 있다', () => {
    for (const { text, blanks } of SAMPLE_SECTION.sentences) {
      expect(blanks.length).toBeGreaterThan(0);
      let last = 0;
      for (const { start, end } of blanks) {
        expect(start).toBeGreaterThanOrEqual(last);
        expect(end).toBeGreaterThan(start);
        expect(end).toBeLessThanOrEqual(text.length);
        last = end;
      }
    }
  });

  it('Figma 화면의 빈칸 정답과 같다', () => {
    const [first, second, third] = SAMPLE_SECTION.sentences.map(({ text, blanks }) =>
      blanks.map(({ start, end }) => text.slice(start, end)),
    );
    expect(first).toEqual(['부호화', '저장', '인출']);
    expect(second).toEqual(['기억']);
    expect(third).toEqual(['단기 기억']);
  });
});
