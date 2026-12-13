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
    expect(result.current.files).toEqual([]);

    act(() => result.current.check([pdf]));
    expect(result.current.errors).toEqual([]);
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    expect(result.current.errors).toEqual([]);
    expect(result.current.files).toEqual([pdf]);
  });

  it('통과한 파일을 이름 자연 정렬로 쌓고, 쌓인 파일과 합쳐 검사한다', () => {
    const { result } = renderHook(() => useFileCheck());
    const week10 = new File(['x'], '10주차.pdf');
    const week2 = new File(['x'], '2주차.pdf');

    act(() => result.current.check([week10]));
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    act(() => result.current.check([week2, week10]));
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });

    // 이미 넣은 10주차는 조용히 하나만 남는다.
    expect(result.current.files).toEqual([week2, week10]);
    expect(result.current.errors).toEqual([]);
  });

  it('쌓인 파일과 합쳐 10개를 넘으면 넘는 파일은 넣지 않고 알린다', () => {
    const { result } = renderHook(() => useFileCheck());
    const ten = Array.from({ length: 10 }, (_, i) => new File(['x'], `${i + 1}.pdf`));

    act(() => result.current.check(ten));
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    act(() => result.current.check([new File(['x'], '11.pdf')]));
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });

    expect(result.current.files).toHaveLength(10);
    expect(result.current.errors).toEqual([{ kind: 'count' }]);
  });

  it('파일을 빼면 목록과 오류 안내에서 빠지고, 되돌리면 제자리로 돌아온다', () => {
    const { result } = renderHook(() => useFileCheck());
    const a = new File(['x'], '1주차.pdf');
    const b = new File(['x'], '2주차.pdf');
    const ppt = new File(['x'], '발표.pptx');

    act(() => result.current.check([a, b, ppt]));
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    expect(result.current.errors).toHaveLength(1);

    act(() => result.current.remove(a));
    expect(result.current.files).toEqual([b]);
    expect(result.current.errors).toEqual([]);

    act(() => result.current.restore(a));
    expect(result.current.files).toEqual([a, b]);

    // 이미 있는 파일은 두 번 넣지 않는다.
    act(() => result.current.restore(a));
    expect(result.current.files).toEqual([a, b]);
  });

  it('뺀 사이 다른 파일로 20MB가 차면 되돌려도 넣지 않는다', () => {
    const { result } = renderHook(() => useFileCheck());
    const big = (name: string) => {
      const file = new File(['x'], name);
      Object.defineProperty(file, 'size', { value: 15 * 1024 * 1024 });
      return file;
    };
    const a = big('1주차.pdf');
    const b = big('2주차.pdf');

    act(() => result.current.check([a]));
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    act(() => result.current.remove(a));
    act(() => result.current.check([b]));
    act(() => {
      vi.advanceTimersByTime(CHECK_MS);
    });
    expect(result.current.files).toEqual([b]);

    act(() => result.current.restore(a));
    expect(result.current.files).toEqual([b]);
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
