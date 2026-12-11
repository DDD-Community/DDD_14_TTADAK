import { describe, expect, it } from 'vitest';

import { getNextPage } from '@/shared/api/pagination';

describe('getNextPage', () => {
  it('남은 페이지가 있으면 다음 페이지 번호를 준다', () => {
    expect(getNextPage({ page: 0, totalPages: 3 })).toBe(1);
  });

  it('마지막 페이지면 undefined를 준다', () => {
    expect(getNextPage({ page: 2, totalPages: 3 })).toBeUndefined();
  });

  it('결과가 없거나 값이 빠지면 undefined를 준다', () => {
    expect(getNextPage({ page: 0, totalPages: 0 })).toBeUndefined();
    expect(getNextPage({})).toBeUndefined();
  });
});
