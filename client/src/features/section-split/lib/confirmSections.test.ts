import { describe, expect, it } from 'vitest';

import { toConfirmSections } from '@/features/section-split/lib/confirmSections';

describe('toConfirmSections', () => {
  it('초안의 회차를 순서대로 제목·키워드·글만 담아 보낸다', () => {
    expect(
      toConfirmSections({
        sections: [
          {
            sectionOrder: 2,
            title: '삼국',
            keywords: ['고구려'],
            charCount: 900,
            estimatedMinutes: 9,
            content: '나',
          },
          {
            sectionOrder: 1,
            title: '선사',
            keywords: ['고인돌'],
            charCount: 800,
            estimatedMinutes: 8,
            content: '가',
          },
        ],
      }),
    ).toEqual([
      { title: '선사', keywords: ['고인돌'], content: '가' },
      { title: '삼국', keywords: ['고구려'], content: '나' },
    ]);
  });

  it('제목이 비면 화면에 보인 "n회차"를 보내고, 키워드는 3개까지 보낸다', () => {
    expect(
      toConfirmSections({
        sections: [{ sectionOrder: 1, title: ' ', keywords: ['a', 'b', 'c', 'd'], content: '글' }],
      }),
    ).toEqual([{ title: '1회차', keywords: ['a', 'b', 'c'], content: '글' }]);
  });

  it('회차가 없으면 빈 목록이다', () => {
    expect(toConfirmSections({})).toEqual([]);
  });
});
