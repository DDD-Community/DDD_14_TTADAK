import { act, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { Toaster } from '@/shared/ui/Toast';
import { toast, useToastStore } from '@/shared/ui/toast-store';

describe('Toast', () => {
  beforeEach(() => {
    vi.useFakeTimers({ shouldAdvanceTime: true });
    useToastStore.setState({ toasts: [] });
  });
  afterEach(() => {
    vi.useRealTimers();
  });

  it('toast()로 띄운 문구를 status 영역에 보여 주고 3초 뒤 닫는다', () => {
    render(<Toaster />);

    act(() => {
      toast({ message: '닉네임을 바꿨어요' });
    });
    expect(screen.getByRole('status')).toHaveTextContent('닉네임을 바꿨어요');

    act(() => {
      vi.advanceTimersByTime(3000);
    });
    expect(screen.queryByText('닉네임을 바꿨어요')).not.toBeInTheDocument();
  });

  it('액션 버튼을 누르면 콜백을 부르고 토스트를 닫는다', async () => {
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
    const onUndo = vi.fn();
    render(<Toaster />);

    act(() => {
      toast({
        message: '1회차와 2회차를 합쳤어요',
        action: { label: '되돌리기', onClick: onUndo },
      });
    });
    await user.click(screen.getByRole('button', { name: '되돌리기' }));

    expect(onUndo).toHaveBeenCalledTimes(1);
    expect(screen.queryByText('1회차와 2회차를 합쳤어요')).not.toBeInTheDocument();
  });

  it('마우스를 올려 두면 시간이 지나도 닫지 않는다', async () => {
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
    render(<Toaster />);
    act(() => {
      toast({ message: '자료를 삭제했어요' });
    });

    await user.hover(screen.getByText('자료를 삭제했어요'));
    act(() => {
      vi.advanceTimersByTime(5000);
    });

    expect(screen.getByText('자료를 삭제했어요')).toBeInTheDocument();
  });

  it('모달 Dialog가 열려 있으면 토스트를 그 안에 그려 누를 수 있게 한다', async () => {
    const dialog = document.createElement('dialog');
    document.body.append(dialog);
    dialog.showModal();
    render(<Toaster />);

    act(() => {
      toast({ message: '모달 위 토스트' });
    });

    expect(dialog).toContainElement(screen.getByText('모달 위 토스트'));
    dialog.remove();
  });
});
