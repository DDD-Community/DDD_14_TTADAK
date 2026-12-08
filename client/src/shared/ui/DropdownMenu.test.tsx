import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { DropdownMenu } from '@/shared/ui/DropdownMenu';

const setup = () => {
  const onRename = vi.fn();
  const onDelete = vi.fn();
  render(
    <DropdownMenu
      label="자료 더보기"
      items={[
        { label: '이름 바꾸기', onSelect: onRename },
        { label: '삭제', onSelect: onDelete, destructive: true },
      ]}
    />,
  );
  return { onRename, onDelete, trigger: screen.getByRole('button', { name: '자료 더보기' }) };
};

describe('DropdownMenu', () => {
  it('버튼을 누르면 메뉴를 열고 첫 항목에 포커스를 둔다', async () => {
    const { trigger } = setup();

    await userEvent.click(trigger);

    expect(trigger).toHaveAttribute('aria-expanded', 'true');
    expect(screen.getByRole('menu')).toBeInTheDocument();
    expect(screen.getByRole('menuitem', { name: '이름 바꾸기' })).toHaveFocus();
  });

  it('키보드로 열고 화살표로 옮겨 Enter로 고른다', async () => {
    const { trigger, onDelete } = setup();
    trigger.focus();

    await userEvent.keyboard('{ArrowDown}');
    await userEvent.keyboard('{ArrowDown}');
    expect(screen.getByRole('menuitem', { name: '삭제' })).toHaveFocus();
    await userEvent.keyboard('{Enter}');

    expect(onDelete).toHaveBeenCalledTimes(1);
    expect(screen.queryByRole('menu')).not.toBeInTheDocument();
    expect(trigger).toHaveFocus();
  });

  it('ESC를 누르면 닫고 열기 버튼으로 포커스를 돌려준다', async () => {
    const { trigger } = setup();
    await userEvent.click(trigger);

    await userEvent.keyboard('{Escape}');

    expect(screen.queryByRole('menu')).not.toBeInTheDocument();
    expect(trigger).toHaveFocus();
  });

  it('메뉴 밖을 누르면 닫는다', async () => {
    const { trigger } = setup();
    await userEvent.click(trigger);

    await userEvent.click(document.body);

    expect(screen.queryByRole('menu')).not.toBeInTheDocument();
  });

  it('고른 항목이 있으면 menuitemradio로 알리고 그 항목에서 연다', async () => {
    render(
      <DropdownMenu
        label="정렬"
        items={[
          { label: '최근 학습 순', onSelect: () => {}, selected: false },
          { label: '이름 순', onSelect: () => {}, selected: true },
        ]}
      />,
    );

    await userEvent.click(screen.getByRole('button', { name: '정렬' }));

    const selected = screen.getByRole('menuitemradio', { name: '이름 순' });
    expect(selected).toHaveAttribute('aria-checked', 'true');
    expect(selected).toHaveFocus();
  });
});
