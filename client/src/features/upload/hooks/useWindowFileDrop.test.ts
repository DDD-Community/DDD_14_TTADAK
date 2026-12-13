import { act, fireEvent, renderHook } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';

import { useWindowFileDrop } from '@/features/upload/hooks/useWindowFileDrop';

const pdf = new File(['%PDF'], '한국사.pdf', { type: 'application/pdf' });

// jsdom에는 DataTransfer가 없어 끌기 이벤트에 필요한 값만 흉내 낸다.
const fileTransfer = (files: File[] = []) => ({ types: ['Files'], files });
const textTransfer = () => ({ types: ['text/plain'], files: [] });

describe('useWindowFileDrop', () => {
  it('파일을 창으로 끌고 오면 끄는 중이 되고, 창 밖으로 나가면 끝난다', () => {
    const { result } = renderHook(() => useWindowFileDrop({ enabled: true, onDrop: vi.fn() }));

    act(() => {
      fireEvent.dragEnter(window, { dataTransfer: fileTransfer() });
    });
    expect(result.current).toBe(true);

    act(() => {
      fireEvent.dragLeave(window, { dataTransfer: fileTransfer() });
    });
    expect(result.current).toBe(false);
  });

  it('자식 요소를 오가며 생기는 enter·leave에는 끄는 중을 유지한다', () => {
    const { result } = renderHook(() => useWindowFileDrop({ enabled: true, onDrop: vi.fn() }));

    act(() => {
      fireEvent.dragEnter(window, { dataTransfer: fileTransfer() });
      fireEvent.dragEnter(document.body, { dataTransfer: fileTransfer() });
      fireEvent.dragLeave(window, { dataTransfer: fileTransfer() });
    });

    expect(result.current).toBe(true);
  });

  it('놓으면 파일을 넘기고 끄는 중을 끝낸다', () => {
    const onDrop = vi.fn();
    const { result } = renderHook(() => useWindowFileDrop({ enabled: true, onDrop }));

    act(() => {
      fireEvent.dragEnter(window, { dataTransfer: fileTransfer() });
      fireEvent.drop(window, { dataTransfer: fileTransfer([pdf]) });
    });

    expect(onDrop).toHaveBeenCalledWith([pdf]);
    expect(result.current).toBe(false);
  });

  it('놓을 때 브라우저가 파일을 여는 기본 동작을 막는다', () => {
    renderHook(() => useWindowFileDrop({ enabled: true, onDrop: vi.fn() }));

    const notCanceled = fireEvent.drop(window, { dataTransfer: fileTransfer([pdf]) });

    expect(notCanceled).toBe(false);
  });

  it('파일이 아닌 글자를 끌 때는 반응하지 않는다', () => {
    const onDrop = vi.fn();
    const { result } = renderHook(() => useWindowFileDrop({ enabled: true, onDrop }));

    act(() => {
      fireEvent.dragEnter(window, { dataTransfer: textTransfer() });
      fireEvent.drop(window, { dataTransfer: textTransfer() });
    });

    expect(result.current).toBe(false);
    expect(onDrop).not.toHaveBeenCalled();
  });

  it('꺼져 있으면 끌기·놓기를 받지 않는다', () => {
    const onDrop = vi.fn();
    const { result } = renderHook(() => useWindowFileDrop({ enabled: false, onDrop }));

    act(() => {
      fireEvent.dragEnter(window, { dataTransfer: fileTransfer() });
      fireEvent.drop(window, { dataTransfer: fileTransfer([pdf]) });
    });

    expect(result.current).toBe(false);
    expect(onDrop).not.toHaveBeenCalled();
  });

  it('끄는 중에 꺼지면 덮개를 내린다', () => {
    const { result, rerender } = renderHook(
      ({ enabled }) => useWindowFileDrop({ enabled, onDrop: vi.fn() }),
      { initialProps: { enabled: true } },
    );
    act(() => {
      fireEvent.dragEnter(window, { dataTransfer: fileTransfer() });
    });

    rerender({ enabled: false });

    expect(result.current).toBe(false);
  });
});
