import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { Button } from '@/shared/ui/Button';

describe('Button', () => {
  it('누르면 onClick을 부른다', async () => {
    const onClick = vi.fn();
    render(<Button onClick={onClick}>저장</Button>);

    await userEvent.click(screen.getByRole('button', { name: '저장' }));

    expect(onClick).toHaveBeenCalledTimes(1);
  });

  it('기본 type은 button이라 폼을 제출하지 않는다', () => {
    render(<Button>저장</Button>);

    expect(screen.getByRole('button', { name: '저장' })).toHaveAttribute('type', 'button');
  });

  it('disabled면 누를 수 없다', async () => {
    const onClick = vi.fn();
    render(
      <Button disabled onClick={onClick}>
        저장
      </Button>,
    );

    await userEvent.click(screen.getByRole('button', { name: '저장' }));

    expect(screen.getByRole('button', { name: '저장' })).toBeDisabled();
    expect(onClick).not.toHaveBeenCalled();
  });

  it('loading이면 처리 중으로 알리고 키보드로 눌러도 onClick을 부르지 않는다', async () => {
    const onClick = vi.fn();
    render(
      <Button loading onClick={onClick}>
        저장
      </Button>,
    );
    const button = screen.getByRole('button', { name: '저장' });

    button.focus();
    await userEvent.keyboard('{Enter}');

    expect(button).toHaveAttribute('aria-busy', 'true');
    expect(button).toHaveAttribute('aria-disabled', 'true');
    expect(onClick).not.toHaveBeenCalled();
  });

  it('form 안의 submit 버튼이 loading이면 입력 칸에서 Enter를 눌러도 다시 제출하지 않는다', async () => {
    const onSubmit = vi.fn((event: SubmitEvent) => event.preventDefault());
    const { container, rerender } = render(
      <form>
        <input aria-label="닉네임" />
        <Button type="submit">저장</Button>
      </form>,
    );
    container.querySelector('form')?.addEventListener('submit', onSubmit);

    await userEvent.type(screen.getByRole('textbox', { name: '닉네임' }), '타닥{Enter}');
    expect(onSubmit).toHaveBeenCalledTimes(1);

    rerender(
      <form>
        <input aria-label="닉네임" />
        <Button type="submit" loading>
          저장
        </Button>
      </form>,
    );
    await userEvent.type(screen.getByRole('textbox', { name: '닉네임' }), '{Enter}');
    await userEvent.click(screen.getByRole('button', { name: '저장' }));

    expect(onSubmit).toHaveBeenCalledTimes(1);
  });

  it('Tab으로 포커스를 받고 Space로 누를 수 있다', async () => {
    const onClick = vi.fn();
    render(<Button onClick={onClick}>저장</Button>);

    await userEvent.tab();
    await userEvent.keyboard(' ');

    expect(screen.getByRole('button', { name: '저장' })).toHaveFocus();
    expect(onClick).toHaveBeenCalledTimes(1);
  });
});
