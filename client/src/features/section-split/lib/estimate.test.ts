import { describe, expect, it } from 'vitest';

import { estimateMinutes, formatMinutes } from '@/features/section-split/lib/estimate';

describe('estimateMinutes', () => {
  it('글자 수 ÷ 100을 1분 단위로 반올림하고, 1분보다 작으면 1분이다', () => {
    expect(estimateMinutes(1243)).toBe(12);
    expect(estimateMinutes(1150)).toBe(12);
    expect(estimateMinutes(656)).toBe(7);
    expect(estimateMinutes(30)).toBe(1);
  });

  it('60분부터는 10분 단위, 10시간부터는 1시간 단위다', () => {
    expect(estimateMinutes(5949)).toBe(59);
    expect(estimateMinutes(6000)).toBe(60);
    expect(estimateMinutes(6449)).toBe(60);
    expect(estimateMinutes(6500)).toBe(70);
    expect(estimateMinutes(60_000)).toBe(600);
    expect(estimateMinutes(62_999)).toBe(600);
    expect(estimateMinutes(63_000)).toBe(660);
  });
});

describe('formatMinutes', () => {
  it('"약 n분", 1시간부터는 시간과 분으로 쓴다', () => {
    expect(formatMinutes(5)).toBe('약 5분');
    expect(formatMinutes(60)).toBe('약 1시간');
    expect(formatMinutes(90)).toBe('약 1시간 30분');
  });
});
