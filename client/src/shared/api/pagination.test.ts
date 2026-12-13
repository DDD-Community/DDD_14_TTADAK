import { describe, expect, it } from 'vitest';

import { getNextPage } from '@/shared/api/pagination';

describe('getNextPage', () => {
  it('다음 페이지가 있으면 요청한 번호의 다음을 준다', () => {
    expect(getNextPage({ hasNext: true }, [], 1)).toBe(2);
  });

  it('마지막 페이지거나 값이 빠지면 undefined를 준다', () => {
    expect(getNextPage({ hasNext: false }, [], 3)).toBeUndefined();
    expect(getNextPage({}, [], 1)).toBeUndefined();
  });
});
