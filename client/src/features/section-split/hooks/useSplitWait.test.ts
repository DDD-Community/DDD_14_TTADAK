import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { useSplitWait } from '@/features/section-split/hooks/useSplitWait';

describe('useSplitWait', () => {
  beforeEach(() => vi.useFakeTimers());
  afterEach(() => vi.useRealTimers());

  it('10초가 지나면 slow, 2분이 지나면 timedOut이 된다', () => {
    const { result } = renderHook(() => useSplitWait(true));
    expect(result.current).toMatchObject({ slow: false, timedOut: false });

    act(() => {
      vi.advanceTimersByTime(10_000);
    });
    expect(result.current).toMatchObject({ slow: true, timedOut: false });

    act(() => {
      vi.advanceTimersByTime(110_000);
    });
    expect(result.current).toMatchObject({ slow: true, timedOut: true });
  });

  it('멈췄다 다시 켜지면 처음부터 잰다', () => {
    const { result, rerender } = renderHook(({ active }) => useSplitWait(active), {
      initialProps: { active: true },
    });
    act(() => {
      vi.advanceTimersByTime(10_000);
    });
    expect(result.current.slow).toBe(true);

    rerender({ active: false });
    expect(result.current.slow).toBe(false);
    rerender({ active: true });
    expect(result.current.slow).toBe(false);
    act(() => {
      vi.advanceTimersByTime(10_000);
    });
    expect(result.current.slow).toBe(true);
  });

  it('restart를 부르면 2분을 처음부터 다시 잰다', () => {
    const { result } = renderHook(() => useSplitWait(true));
    act(() => {
      vi.advanceTimersByTime(120_000);
    });
    expect(result.current.timedOut).toBe(true);

    act(() => result.current.restart());
    expect(result.current).toMatchObject({ slow: false, timedOut: false });
    act(() => {
      vi.advanceTimersByTime(119_000);
    });
    expect(result.current.timedOut).toBe(false);
  });
});
