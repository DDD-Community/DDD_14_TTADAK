import { describe, expect, it } from 'vitest';

import { dropIndex, shiftFor } from '@/features/section-split/hooks/useDragReorder';

// 높이 100, 사이 8인 칸 넷: 가운데는 50, 158, 266, 374.
const rects = [0, 108, 216, 324].map((top) => ({ top, height: 100 }));

describe('dropIndex', () => {
  it('끄는 칸의 가운데가 다른 칸의 가운데를 지나면 그 자리로 간다', () => {
    expect(dropIndex(rects, 0, 0)).toBe(0);
    expect(dropIndex(rects, 0, 107)).toBe(0);
    expect(dropIndex(rects, 0, 109)).toBe(1);
    expect(dropIndex(rects, 0, 400)).toBe(3);
    expect(dropIndex(rects, 3, -217)).toBe(1);
    expect(dropIndex(rects, 3, -500)).toBe(0);
  });
});

describe('shiftFor', () => {
  it('아래로 끌면 사이 칸이 위로, 위로 끌면 아래로 비켜 선다', () => {
    expect([0, 1, 2, 3].map((index) => shiftFor(index, 0, 2, 108))).toEqual([0, -108, -108, 0]);
    expect([0, 1, 2, 3].map((index) => shiftFor(index, 3, 1, 108))).toEqual([0, 108, 108, 0]);
  });
});
