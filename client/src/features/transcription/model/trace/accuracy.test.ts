import { describe, expect, it } from 'vitest';

import { combineAccuracy } from '@/features/transcription/model/trace/accuracy';

describe('combineAccuracy', () => {
  it('처음 판정으로 세고 정수 %로 내림한다', () => {
    expect(combineAccuracy([{ judged: 32, firstCorrect: 29, currentCorrect: 32 }], 'first')).toBe(
      90,
    );
  });

  it('지금 판정 기준이면 고친 칸을 맞음으로 센다', () => {
    expect(combineAccuracy([{ judged: 32, firstCorrect: 29, currentCorrect: 32 }], 'current')).toBe(
      100,
    );
  });

  it('여러 문장의 칸을 합쳐 센다', () => {
    expect(
      combineAccuracy(
        [
          { judged: 32, firstCorrect: 32, currentCorrect: 32 },
          { judged: 10, firstCorrect: 9, currentCorrect: 10 },
        ],
        'first',
      ),
    ).toBe(97);
  });

  it('한 칸이라도 처음에 틀리면 100%가 아니다', () => {
    expect(
      combineAccuracy([{ judged: 200, firstCorrect: 199, currentCorrect: 200 }], 'first'),
    ).toBe(99);
  });

  it('판정이 난 칸이 없으면 값이 없다', () => {
    expect(combineAccuracy([], 'first')).toBeNull();
    expect(
      combineAccuracy([{ judged: 0, firstCorrect: 0, currentCorrect: 0 }], 'first'),
    ).toBeNull();
  });
});
