import { act, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, describe, expect, it, vi } from 'vitest';

import { dialog, useDialogStore } from '@/shared/ui/dialog-store';
import { DialogHost } from '@/shared/ui/DialogHost';

afterEach(() => {
  act(() => useDialogStore.setState({ current: null }));
});

const open = (options: Parameters<typeof dialog>[0]) => {
  let result!: Promise<boolean>;
  act(() => {
    result = dialog(options);
  });
  return result;
};

describe('dialog()', () => {
  it('확인을 누르면 onConfirm을 부르고 true로 끝난다', async () => {
    render(<DialogHost />);
    const onConfirm = vi.fn();
    const result = open({
      title: '이 회차를 뺄까요?',
      confirmLabel: '빼기',
      destructive: true,
      onConfirm,
    });

    await userEvent.click(screen.getByRole('button', { name: '빼기' }));

    await expect(result).resolves.toBe(true);
    expect(onConfirm).toHaveBeenCalledTimes(1);
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('취소하면 onCancel을 부르고 false로 끝난다', async () => {
    render(<DialogHost />);
    const onCancel = vi.fn();
    const result = open({ title: '이 회차를 뺄까요?', confirmLabel: '빼기', onCancel });

    await userEvent.click(screen.getByRole('button', { name: '취소' }));

    await expect(result).resolves.toBe(false);
    expect(onCancel).toHaveBeenCalledTimes(1);
  });

  it('onConfirm이 Promise면 끝날 때까지 로딩이고, 실패하면 창을 열어 둔다', async () => {
    render(<DialogHost />);
    let reject!: (error: Error) => void;
    const onConfirm = () =>
      new Promise((_, r) => {
        reject = r;
      });
    void open({ title: '자료를 지울까요?', confirmLabel: '지우기', onConfirm });

    await userEvent.click(screen.getByRole('button', { name: '지우기' }));
    expect(screen.getByRole('button', { name: '지우기' })).toHaveAttribute('aria-busy', 'true');
    expect(screen.getByRole('button', { name: '취소' })).toBeDisabled();

    await act(async () => reject(new Error('실패')));

    await waitFor(() =>
      expect(screen.getByRole('button', { name: '지우기' })).not.toHaveAttribute('aria-busy'),
    );
    expect(screen.getByRole('dialog', { name: '자료를 지울까요?' })).toBeInTheDocument();
  });

  it('하나가 열려 있을 때 또 부르면 앞의 것은 false로 끝나고 새 창만 보인다', async () => {
    render(<DialogHost />);
    const first = open({ title: '첫 번째', confirmLabel: '확인' });
    void open({ title: '두 번째', confirmLabel: '확인' });

    await expect(first).resolves.toBe(false);
    expect(screen.getAllByRole('dialog')).toHaveLength(1);
    expect(screen.getByRole('dialog', { name: '두 번째' })).toBeInTheDocument();
  });
});
