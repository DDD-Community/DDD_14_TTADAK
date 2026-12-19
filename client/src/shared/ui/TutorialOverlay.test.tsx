import { fireEvent, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { TutorialOverlay, type TutorialStep } from '@/shared/ui/TutorialOverlay';

const Screen = ({ open, onClose }: { open: boolean; onClose: () => void }) => {
  const steps: TutorialStep[] = [
    {
      target: () => document.getElementById('lines'),
      title: '회색 글자 위에 그대로 따라 쳐요',
      description: '맞게 친 글자는 진하게 바뀌어요.',
      placement: 'right',
    },
    {
      target: () => document.getElementById('progress'),
      title: '진행 상황을 알 수 있어요',
      description: '지금까지 얼마나 썼는지 볼 수 있어요.',
      placement: 'bottom',
      align: 'end',
    },
    {
      target: () => document.getElementById('missing'),
      title: '없는 요소',
      description: '그리지 않는다',
      placement: 'top',
    },
  ];
  return (
    <>
      <div id="progress" />
      <div id="lines" />
      <input aria-label="뒤 입력 칸" />
      <TutorialOverlay
        open={open}
        steps={steps}
        actionLabel="따라쓰기 시작하기"
        onClose={onClose}
        label="따라 쓰기 안내"
      />
    </>
  );
};

describe('TutorialOverlay', () => {
  it('강조할 요소가 있는 단계만 번호를 붙여 보이고, 시작 버튼에 포커스를 준다', () => {
    render(<Screen open onClose={vi.fn()} />);

    const dialog = screen.getByRole('dialog', { name: '따라 쓰기 안내' });
    const items = within(dialog).getAllByRole('listitem');
    expect(items).toHaveLength(2);
    expect(items[0]).toHaveTextContent('1회색 글자 위에 그대로 따라 쳐요');
    expect(items[1]).toHaveTextContent('2진행 상황을 알 수 있어요');
    expect(screen.getByRole('button', { name: '따라쓰기 시작하기' })).toHaveFocus();
  });

  it('안내 카드는 번호 차례로 떠오르고, 시작 버튼은 모든 카드 다음에 떠오른다', () => {
    render(<Screen open onClose={vi.fn()} />);

    const items = within(screen.getByRole('dialog')).getAllByRole('listitem');
    // 셋째 단계는 강조할 요소가 없어 빠지지만, 남은 카드는 번호 차례를 그대로 쓴다
    expect(items.map((item) => item.style.animationDelay)).toEqual(['150ms', '300ms']);
    expect(screen.getByRole('button', { name: '따라쓰기 시작하기' }).style.animationDelay).toBe(
      '600ms',
    );
  });

  it('아무 키나 누르면 닫고, 그 키는 뒤 화면으로 넘기지 않는다', async () => {
    const user = userEvent.setup();
    const onClose = vi.fn();
    const onBehindKey = vi.fn();
    render(<Screen open onClose={onClose} />);
    screen.getByLabelText('뒤 입력 칸').addEventListener('keydown', onBehindKey);
    screen.getByLabelText('뒤 입력 칸').focus();

    await user.keyboard('가');

    expect(onClose).toHaveBeenCalledOnce();
    expect(onBehindKey).not.toHaveBeenCalled();
    expect(screen.getByLabelText('뒤 입력 칸')).toHaveValue('');
  });

  it('아무 곳이나 누르면 닫는다', () => {
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    // 누르는 동안에는 닫지 않는다. 떼는 순간과 클릭이 뒤 화면으로 가지 않게 클릭이 끝나면 닫는다
    fireEvent.pointerDown(screen.getByRole('dialog'));
    expect(onClose).not.toHaveBeenCalled();
    fireEvent.click(screen.getByRole('dialog'));

    expect(onClose).toHaveBeenCalledOnce();
  });

  it('시작 버튼으로 닫는다', async () => {
    const user = userEvent.setup();
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    await user.click(screen.getByRole('button', { name: '따라쓰기 시작하기' }));

    expect(onClose).toHaveBeenCalledOnce();
  });

  it('키를 누르는 동안에는 열어 두고, 뗄 때 닫는다', () => {
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    fireEvent.keyDown(window, { key: 'a' });
    expect(onClose).not.toHaveBeenCalled();
    fireEvent.keyUp(window, { key: 'a' });

    expect(onClose).toHaveBeenCalledOnce();
  });

  it('수식 키만 누르면 닫지 않고, 단축키는 막지 않고 닫는다', () => {
    const onClose = vi.fn();
    render(<Screen open onClose={onClose} />);

    fireEvent.keyDown(window, { key: 'Shift' });
    fireEvent.keyUp(window, { key: 'Shift' });
    expect(onClose).not.toHaveBeenCalled();

    const notPrevented = fireEvent.keyDown(window, { key: 'r', metaKey: true });
    expect(notPrevented).toBe(true);
    expect(onClose).toHaveBeenCalledOnce();
  });

  it('안내 카드를 대화 상자의 설명으로 잇는다', () => {
    render(<Screen open onClose={vi.fn()} />);

    expect(screen.getByRole('dialog')).toHaveAccessibleDescription(
      /회색 글자 위에 그대로 따라 쳐요/,
    );
  });

  it('닫혀 있으면 아무것도 그리지 않고 키를 막지 않는다', async () => {
    const user = userEvent.setup();
    const onClose = vi.fn();
    render(<Screen open={false} onClose={onClose} />);

    await user.type(screen.getByLabelText('뒤 입력 칸'), '가');

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.getByLabelText('뒤 입력 칸')).toHaveValue('가');
    expect(onClose).not.toHaveBeenCalled();
  });
});
