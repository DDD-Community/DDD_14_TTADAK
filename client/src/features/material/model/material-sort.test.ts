import { describe, expect, it } from 'vitest';

import { DEFAULT_MATERIAL_SORT, parseMaterialSort } from '@/features/material/model/material-sort';

describe('parseMaterialSort', () => {
  it('아는 정렬 값은 그대로 준다', () => {
    expect(parseMaterialSort('RECENTLY_ADDED')).toBe('RECENTLY_ADDED');
    expect(parseMaterialSort('TITLE')).toBe('TITLE');
  });

  it('모르는 값이나 빈 값은 기본값(최근 학습 순)으로 바꾼다', () => {
    expect(parseMaterialSort('oldest')).toBe(DEFAULT_MATERIAL_SORT);
    expect(parseMaterialSort(undefined)).toBe('RECENTLY_STUDIED');
  });
});
