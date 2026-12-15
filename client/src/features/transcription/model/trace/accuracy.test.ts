import { describe, expect, it } from 'vitest';

import { combineAccuracy } from '@/features/transcription/model/trace/accuracy';

describe('combineAccuracy', () => {
  it('처음 판정으로 세고 정수 %로 내림한다', () => {
    expect(combineAccuracy([{ judged: 32, firstCorrect: 29 }])).toBe(90);
  });

  it('여러 문장의 칸을 합쳐 센다', () => {
    expect(
      combineAccuracy([
        { judged: 32, firstCorrect: 32 },
        { judged: 10, firstCorrect: 9 },
      ]),
    ).toBe(97);
  });

  it('한 칸이라도 처음에 틀리면 100%가 아니다', () => {
    expect(combineAccuracy([{ judged: 200, firstCorrect: 199 }])).toBe(99);
  });

  it('판정이 난 칸이 없으면 값이 없다', () => {
    expect(combineAccuracy([])).toBeNull();
    expect(combineAccuracy([{ judged: 0, firstCorrect: 0 }])).toBeNull();
  });
});
