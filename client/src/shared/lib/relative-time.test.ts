import { describe, expect, it } from 'vitest';

import { formatAddedAt, formatRelativeTime } from '@/shared/lib/relative-time';

// 로컬 시각으로 만든다. 날짜 경계("어제")는 로컬 자정 기준이다.
const NOW = new Date(2026, 11, 11, 15, 0);
const at = (year: number, month: number, day: number, hours = 0, minutes = 0, seconds = 0) =>
  new Date(year, month, day, hours, minutes, seconds);

describe('formatRelativeTime', () => {
  it('1분 미만이면 방금이라고 쓴다', () => {
    expect(formatRelativeTime(at(2026, 11, 11, 14, 59, 30), NOW)).toBe('방금');
  });

  it('미래 시각(시계 오차)도 방금이라고 쓴다', () => {
    expect(formatRelativeTime(at(2026, 11, 11, 15, 5), NOW)).toBe('방금');
  });

  it('같은 날이면 분·시간 단위로 쓴다', () => {
    expect(formatRelativeTime(at(2026, 11, 11, 14, 30), NOW)).toBe('30분 전');
    expect(formatRelativeTime(at(2026, 11, 11, 13, 0), NOW)).toBe('2시간 전');
  });

  it('전날이면 어제라고 쓴다', () => {
    expect(formatRelativeTime(at(2026, 11, 10, 9, 0), NOW)).toBe('어제');
  });

  it('며칠 전·지난주·지난달을 쓴다', () => {
    expect(formatRelativeTime(at(2026, 11, 8, 15, 0), NOW)).toBe('3일 전');
    expect(formatRelativeTime(at(2026, 11, 3, 15, 0), NOW)).toBe('지난주');
    expect(formatRelativeTime(at(2026, 10, 5, 15, 0), NOW)).toBe('지난달');
  });

  it('ISO 문자열도 받는다', () => {
    expect(formatRelativeTime(at(2026, 11, 11, 13, 0).toISOString(), NOW)).toBe('2시간 전');
  });
});

describe('formatAddedAt', () => {
  it('"전"으로 끝나면 "에 넣음"을 붙인다', () => {
    expect(formatAddedAt(at(2026, 11, 8, 15, 0), NOW)).toBe('3일 전에 넣음');
  });

  it('어제·지난주·방금은 " 넣음"을 붙인다', () => {
    expect(formatAddedAt(at(2026, 11, 10, 9, 0), NOW)).toBe('어제 넣음');
    expect(formatAddedAt(at(2026, 11, 3, 15, 0), NOW)).toBe('지난주 넣음');
    expect(formatAddedAt(at(2026, 11, 11, 14, 59, 30), NOW)).toBe('방금 넣음');
  });
});
