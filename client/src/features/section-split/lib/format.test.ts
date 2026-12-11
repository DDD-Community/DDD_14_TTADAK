import { describe, expect, it } from 'vitest';

import {
  formatChars,
  formatMinutes,
  sectionTitle,
  visibleKeywords,
} from '@/features/section-split/lib/format';

describe('formatChars', () => {
  it('글자 수를 세 자리마다 쉼표를 찍어 "n자"로 보인다', () => {
    expect(formatChars(912)).toBe('912자');
    expect(formatChars(5582)).toBe('5,582자');
    expect(formatChars(100000)).toBe('100,000자');
  });
});

describe('formatMinutes', () => {
  it('서버가 준 예상 시간을 "약 n분"으로 보인다', () => {
    expect(formatMinutes(12)).toBe('약 12분');
    expect(formatMinutes(1000)).toBe('약 1,000분');
  });
});

describe('sectionTitle', () => {
  it('제목이 있으면 그대로 쓴다', () => {
    expect(sectionTitle({ sectionOrder: 2, title: '고려시대' })).toBe('고려시대');
  });

  it('AI가 제목을 만들지 못해 비어 있으면 "n회차"로 보인다', () => {
    expect(sectionTitle({ sectionOrder: 3, title: '' })).toBe('3회차');
    expect(sectionTitle({ sectionOrder: 3, title: '  ' })).toBe('3회차');
    expect(sectionTitle({ sectionOrder: 4 })).toBe('4회차');
  });
});

describe('visibleKeywords', () => {
  it('키워드는 앞에서 3개까지만 보인다', () => {
    expect(visibleKeywords(['a', 'b', 'c', 'd'])).toEqual(['a', 'b', 'c']);
  });

  it('빈 키워드는 빼고, 키워드가 없으면 빈 목록이다', () => {
    expect(visibleKeywords(['a', ' ', 'b'])).toEqual(['a', 'b']);
    expect(visibleKeywords(undefined)).toEqual([]);
  });
});
