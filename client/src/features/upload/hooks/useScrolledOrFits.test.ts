import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { useScrolledOrFits } from '@/features/upload/hooks/useScrolledOrFits';

const setPage = ({ scrollY, scrollHeight }: { scrollY: number; scrollHeight: number }) => {
  Object.defineProperty(window, 'scrollY', { configurable: true, value: scrollY });
  Object.defineProperty(document.documentElement, 'scrollHeight', {
    configurable: true,
    value: scrollHeight,
  });
};

describe('useScrolledOrFits', () => {
  beforeEach(() => {
    vi.stubGlobal(
      'ResizeObserver',
      class {
        observe() {}
        disconnect() {}
      },
    );
    Object.defineProperty(window, 'innerHeight', { configurable: true, value: 945 });
  });
  afterEach(() => {
    vi.unstubAllGlobals();
    setPage({ scrollY: 0, scrollHeight: 0 });
  });

  it('스크롤할 수 있는 페이지의 맨 위에서는 숨기고, 조금이라도 내려가면 보여 준다', () => {
    setPage({ scrollY: 0, scrollHeight: 1200 });
    const { result } = renderHook(() => useScrolledOrFits());
    expect(result.current).toBe(false);

    act(() => {
      setPage({ scrollY: 1, scrollHeight: 1200 });
      window.dispatchEvent(new Event('scroll'));
    });
    expect(result.current).toBe(true);

    act(() => {
      setPage({ scrollY: 0, scrollHeight: 1200 });
      window.dispatchEvent(new Event('scroll'));
    });
    expect(result.current).toBe(false);
  });

  it('스크롤이 생기지 않는 짧은 페이지에서는 맨 위에서도 보여 준다', () => {
    setPage({ scrollY: 0, scrollHeight: 945 });
    const { result } = renderHook(() => useScrolledOrFits());

    expect(result.current).toBe(true);
  });
});
