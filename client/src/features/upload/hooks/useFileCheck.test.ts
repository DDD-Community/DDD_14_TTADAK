import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { CHECK_MS, useFileCheck } from '@/features/upload/hooks/useFileCheck';

const pdf = new File(['%PDF'], '한국사.pdf', { type: 'application/pdf' });

describe('useFileCheck', () => {
  beforeEach(() => vi.useFakeTimers());
  afterEach(() => vi.useRealTimers());

  it('파일을 받으면 검사 중이 되고, Figma 프로토타입 시간(1.2초)이 지나면 끝난다', () => {
    const { result } = renderHook(() => useFileCheck());
    expect(result.current.checking).toBe(false);

    act(() => result.current.check([pdf]));
    expect(result.current.checking).toBe(true);

    act(() => {
      vi.advanceTimersByTime(CHECK_MS - 1);
    });
    expect(result.current.checking).toBe(true);

    act(() => {
      vi.advanceTimersByTime(1);
    });
    expect(result.current.checking).toBe(false);
  });

  it('검사가 끝나야 결과를 내고, 새 파일을 고르면 이전 오류를 지운다', () => {
    const { result } = renderHook(() => useFileCheck());
    const ppt = new File(['x'], '발표.pptx');

    act(() => result.current.check([ppt]));
    expect(result.current.errors).toEqual([]);
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    expect(result.current.errors).toEqual([{ kind: 'ppt' }]);
    expect(result.current.accepted).toEqual([]);

    act(() => result.current.check([pdf]));
    expect(result.current.errors).toEqual([]);
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    expect(result.current.errors).toEqual([]);
    expect(result.current.accepted).toEqual([pdf]);
  });

  it('빈 목록은 검사하지 않는다', () => {
    const { result } = renderHook(() => useFileCheck());

    act(() => result.current.check([]));

    expect(result.current.checking).toBe(false);
  });

  it('화면을 떠나면 타이머를 지운다', () => {
    const { result, unmount } = renderHook(() => useFileCheck());
    act(() => result.current.check([pdf]));

    unmount();

    expect(vi.getTimerCount()).toBe(0);
  });
});
