import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { useState } from 'react';
import { describe, expect, it, vi } from 'vitest';

import { Dialog } from '@/shared/ui/Dialog';

const Harness = ({
  onConfirm = () => {},
  onCancelClick,
}: {
  onConfirm?: () => void;
  onCancelClick?: () => void;
}) => {
  const [open, setOpen] = useState(false);
  return (
    <>
      <button type="button" onClick={() => setOpen(true)}>
        로그아웃
      </button>
      <Dialog
        open={open}
        onOpenChange={setOpen}
        title="로그아웃할까요?"
        description="다시 로그인하면 올린 자료를 그대로 볼 수 있어요."
        confirmLabel="로그아웃"
        onConfirm={onConfirm}
        onCancelClick={onCancelClick}
      />
    </>
  );
};

describe('Dialog', () => {
  it('열면 제목과 설명으로 읽히는 모달 창을 보여 주고 첫 버튼에 포커스를 둔다', async () => {
    render(<Harness />);

    await userEvent.click(screen.getByRole('button', { name: '로그아웃' }));

    const dialog = screen.getByRole('dialog', { name: '로그아웃할까요?' });
    expect(dialog).toHaveAccessibleDescription('다시 로그인하면 올린 자료를 그대로 볼 수 있어요.');
    expect(screen.getByRole('button', { name: '취소' })).toHaveFocus();
  });

  it('ESC를 누르면 닫힌다', async () => {
    render(<Harness />);
    await userEvent.click(screen.getByRole('button', { name: '로그아웃' }));

    await userEvent.keyboard('{Escape}');

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('취소를 누르면 닫히고 확인은 부르지 않는다', async () => {
    const onConfirm = vi.fn();
    render(<Harness onConfirm={onConfirm} />);
    await userEvent.click(screen.getByRole('button', { name: '로그아웃' }));

    await userEvent.click(screen.getByRole('button', { name: '취소' }));

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(onConfirm).not.toHaveBeenCalled();
  });

  it('onCancelClick을 주면 취소 버튼은 그것만 부르고, ESC는 그대로 닫는다', async () => {
    const onCancelClick = vi.fn();
    render(<Harness onCancelClick={onCancelClick} />);
    await userEvent.click(screen.getByRole('button', { name: '로그아웃' }));

    await userEvent.click(screen.getByRole('button', { name: '취소' }));
    expect(onCancelClick).toHaveBeenCalledOnce();
    expect(screen.getByRole('dialog')).toBeInTheDocument();

    await userEvent.keyboard('{Escape}');
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(onCancelClick).toHaveBeenCalledOnce();
  });

  it('확인 버튼을 누르면 onConfirm을 부른다', async () => {
    const onConfirm = vi.fn();
    render(<Harness onConfirm={onConfirm} />);
    await userEvent.click(screen.getByRole('button', { name: '로그아웃' }));

    await userEvent.click(
      within(screen.getByRole('dialog')).getByRole('button', { name: '로그아웃' }),
    );

    expect(onConfirm).toHaveBeenCalledTimes(1);
  });

  it('확인 처리 중에는 ESC와 취소로 닫히지 않는다', async () => {
    const onOpenChange = vi.fn();
    render(
      <Dialog
        open
        onOpenChange={onOpenChange}
        title="정말 탈퇴할까요?"
        confirmLabel="탈퇴하기"
        destructive
        confirmLoading
        onConfirm={() => {}}
      />,
    );

    await userEvent.keyboard('{Escape}');
    await userEvent.click(screen.getByRole('button', { name: '취소' }));

    expect(onOpenChange).not.toHaveBeenCalled();
    expect(screen.getByRole('dialog')).toBeInTheDocument();
  });

  it('icon을 주면 제목 위에 그린다', () => {
    render(
      <Dialog
        open
        onOpenChange={() => {}}
        title="다시 나눌까요?"
        icon={<span data-testid="dialog-icon" />}
        confirmLabel="다시 나누기"
        onConfirm={() => {}}
      />,
    );

    const dialog = screen.getByRole('dialog', { name: '다시 나눌까요?' });
    const icon = within(dialog).getByTestId('dialog-icon');
    const heading = within(dialog).getByRole('heading', { name: '다시 나눌까요?' });
    expect(icon.compareDocumentPosition(heading) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  });
});
