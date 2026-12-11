import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { DraftReview } from '@/features/section-split/components/DraftReview';
import { DialogHost, Toaster } from '@/shared/ui';

const draft = {
  materialTitle: '한국사',
  sectionCount: 2,
  charCount: 1800,
  estimatedMinutes: 18,
  sections: [
    {
      sectionOrder: 1,
      title: '고려시대',
      keywords: ['왕건'],
      charCount: 900,
      estimatedMinutes: 9,
      content: '가'.repeat(900),
    },
    {
      sectionOrder: 2,
      title: '조선시대',
      keywords: ['세종'],
      charCount: 900,
      estimatedMinutes: 9,
      content: '나'.repeat(900),
    },
  ],
};

const renderReview = () => {
  const onConfirm = vi.fn();
  render(
    <>
      <DraftReview draft={draft} onConfirm={onConfirm} onRegenerate={() => {}} />
      <DialogHost />
      <Toaster />
    </>,
  );
  return { onConfirm };
};

const cardTitles = () =>
  screen.getAllByRole('article').map((card) => card.getAttribute('aria-label'));

describe('DraftReview 제목 수정', () => {
  it('⋯ 메뉴의 제목 수정으로 제목을 바꾸고, 확정할 때 바꾼 제목을 보낸다', async () => {
    const user = userEvent.setup();
    const { onConfirm } = renderReview();

    await user.click(screen.getByRole('button', { name: '1회차 더보기' }));
    await user.click(screen.getByRole('menuitem', { name: '제목 수정' }));
    const input = screen.getByRole('textbox', { name: '1회차 제목' });
    expect(input).toHaveFocus();
    expect(input).toHaveValue('고려시대');
    expect(screen.getByText('4 / 30')).toBeVisible();

    await user.clear(input);
    await user.type(input, '고려 전기{Enter}');

    expect(cardTitles()).toEqual(['1회차 고려 전기', '2회차 조선시대']);
    await user.click(screen.getByRole('button', { name: '이대로 시작하기' }));
    expect(onConfirm.mock.calls[0]?.[0].map((item: { title: string }) => item.title)).toEqual([
      '고려 전기',
      '조선시대',
    ]);
  });

  it('제목을 누르면 고칠 수 있고, 고치는 동안 다른 버튼은 누를 수 없다', async () => {
    const user = userEvent.setup();
    renderReview();

    await user.click(screen.getByRole('button', { name: '2회차 제목 수정: 조선시대' }));

    expect(screen.getByRole('textbox', { name: '2회차 제목' })).toHaveFocus();
    expect(screen.getByRole('button', { name: '전체 다시 나누기' })).toBeDisabled();
    expect(screen.getByRole('button', { name: '이대로 시작하기' })).toBeDisabled();
    expect(screen.getByRole('button', { name: '1회차 더보기' })).toBeDisabled();
    expect(screen.queryByRole('button', { name: /1회차 제목 수정/ })).not.toBeInTheDocument();
  });

  it('비우면 저장하지 않고 키워드 자리에 오류를 보인다', async () => {
    const user = userEvent.setup();
    renderReview();

    await user.click(screen.getByRole('button', { name: '1회차 제목 수정: 고려시대' }));
    const input = screen.getByRole('textbox', { name: '1회차 제목' });
    await user.clear(input);
    await user.type(input, '   {Enter}');

    expect(input).toHaveAttribute('aria-invalid', 'true');
    expect(input).toHaveAccessibleDescription('제목을 1글자 이상 입력해주세요');
    const card = screen.getAllByRole('article')[0];
    expect(within(card).queryByText('#왕건')).not.toBeInTheDocument();

    await user.type(input, '가{Enter}');
    expect(cardTitles()[0]).toBe('1회차 가');
    expect(within(card).getByText('#왕건')).toBeVisible();
  });

  it('30자까지만 들어간다', async () => {
    const user = userEvent.setup();
    renderReview();

    await user.click(screen.getByRole('button', { name: '1회차 제목 수정: 고려시대' }));
    const input = screen.getByRole('textbox', { name: '1회차 제목' });
    await user.clear(input);
    await user.type(input, '가'.repeat(31));

    expect(input).toHaveValue('가'.repeat(30));
    expect(screen.getByText('30 / 30')).toBeVisible();
  });

  it('ESC를 누르면 고치기 전으로 돌린다', async () => {
    const user = userEvent.setup();
    renderReview();

    await user.click(screen.getByRole('button', { name: '1회차 제목 수정: 고려시대' }));
    await user.type(screen.getByRole('textbox', { name: '1회차 제목' }), ' 후기{Escape}');

    expect(screen.queryByRole('textbox')).not.toBeInTheDocument();
    expect(cardTitles()[0]).toBe('1회차 고려시대');
    expect(screen.getByRole('button', { name: '이대로 시작하기' })).toBeEnabled();
  });
});

describe('DraftReview 회차 빼기', () => {
  const chooseRemove = async (user: ReturnType<typeof userEvent.setup>, order: number) => {
    await user.click(screen.getByRole('button', { name: `${order}회차 더보기` }));
    await user.click(screen.getByRole('menuitem', { name: '이 회차 빼기' }));
  };

  it('먼저 묻고, 빼면 뒤 회차 번호가 앞당겨지고 확정에서 빠진다', async () => {
    const user = userEvent.setup();
    const { onConfirm } = renderReview();

    await chooseRemove(user, 1);
    const confirmDialog = screen.getByRole('dialog', { name: '‘1회차 · 고려시대’를 뺄까요?' });
    expect(confirmDialog).toHaveAccessibleDescription(
      '뺀 회차는 학습 목록에 나오지 않아요.뒤 회차 번호는 하나씩 앞당겨져요.',
    );
    await user.click(within(confirmDialog).getByRole('button', { name: '빼기' }));

    expect(cardTitles()).toEqual(['1회차 조선시대']);
    expect(screen.getByText('900자', { selector: 'dd' })).toBeVisible();
    // 빼서 하나가 남아도 짧은 자료 안내로 바꾸지 않는다.
    expect(screen.getByRole('heading', { name: '회차를 확인하고 조정해 주세요' })).toBeVisible();
    await user.click(screen.getByRole('button', { name: '이대로 시작하기' }));
    expect(onConfirm.mock.calls[0]?.[0]).toHaveLength(1);
  });

  it('취소하면 그대로 둔다', async () => {
    const user = userEvent.setup();
    renderReview();

    await chooseRemove(user, 2);
    await user.click(screen.getByRole('button', { name: '취소' }));

    expect(cardTitles()).toEqual(['1회차 고려시대', '2회차 조선시대']);
  });

  it('마지막 회차는 뺄 수 없다고 알린다', async () => {
    const user = userEvent.setup();
    renderReview();
    await chooseRemove(user, 2);
    await user.click(screen.getByRole('button', { name: '빼기' }));

    await chooseRemove(user, 1);

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.getByText('필사할 회차를 하나 이상 남겨 주세요.')).toBeVisible();
    expect(cardTitles()).toEqual(['1회차 고려시대']);
  });
});
