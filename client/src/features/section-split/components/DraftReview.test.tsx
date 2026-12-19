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
    expect(screen.getByText('필사할 회차를 하나 이상 남겨주세요.')).toBeVisible();
    expect(cardTitles()).toEqual(['1회차 고려시대']);
  });
});

describe('DraftReview 직접 내용 수정하기', () => {
  const paragraphDraft = {
    ...draft,
    sections: [
      { ...draft.sections[0], content: '첫 문단\n\n둘째 문단\n\n셋째 문단', charCount: 13 },
      draft.sections[1],
    ],
  };

  const openEditor = async (user: ReturnType<typeof userEvent.setup>) => {
    const onConfirm = vi.fn();
    render(
      <>
        <DraftReview draft={paragraphDraft} onConfirm={onConfirm} />
        <Toaster />
      </>,
    );
    await user.click(screen.getByRole('button', { name: '1회차 더보기' }));
    await user.click(screen.getByRole('menuitem', { name: '직접 내용 수정하기' }));
    return { onConfirm };
  };

  const editorItems = () =>
    within(screen.getByRole('list', { name: '수정할 회차' }))
      .getAllByRole('button')
      .map((button) => button.textContent);

  it('문단 사이에서 나누고 저장하면 회차 목록과 확정에 나눈 회차가 들어간다', async () => {
    const user = userEvent.setup();
    const { onConfirm } = await openEditor(user);

    expect(screen.getByRole('heading', { name: '직접 내용 수정하기' })).toBeVisible();
    expect(screen.getByRole('button', { name: /1회차고려시대/ })).toHaveAttribute(
      'aria-current',
      'true',
    );
    // 회차의 첫 문단 앞에는 나누는 자리가 없다.
    expect(screen.queryByRole('button', { name: '1회차 0번째 문단 뒤에서 나누기' })).toBeNull();

    await user.click(screen.getByRole('button', { name: '1회차 2번째 문단 뒤에서 나누기' }));

    expect(await screen.findByText('1회차를 2개로 나눴어요')).toBeVisible();
    expect(editorItems()).toEqual([
      expect.stringContaining('1회차고려시대'),
      expect.stringContaining('2회차2회차'),
      expect.stringContaining('3회차조선시대'),
    ]);

    await user.click(screen.getByRole('button', { name: '저장하기' }));
    expect(cardTitles()).toEqual(['1회차 고려시대', '2회차 2회차', '3회차 조선시대']);

    await user.click(screen.getByRole('button', { name: '이대로 시작하기' }));
    expect(onConfirm.mock.calls[0]?.[0]).toMatchObject([
      { title: '고려시대', content: '첫 문단\n\n둘째 문단' },
      { title: '', keywords: ['왕건'], content: '셋째 문단' },
      { title: '조선시대' },
    ]);
  });

  it('문단을 눌러 글자를 고치면 저장할 때 확정에 고친 글이 들어간다', async () => {
    const user = userEvent.setup();
    const { onConfirm } = await openEditor(user);

    await user.click(screen.getByRole('button', { name: '1회차 2번째 문단 고치기' }));
    const field = screen.getByRole('textbox', { name: '1회차 2번째 문단' });
    expect(field).toHaveFocus();
    await user.clear(field);
    await user.type(field, '고친 문단{Enter}');

    expect(screen.getByRole('button', { name: '1회차 2번째 문단 고치기' })).toHaveTextContent(
      '고친 문단',
    );
    // ESC는 고치기 전으로 돌린다.
    await user.click(screen.getByRole('button', { name: '1회차 1번째 문단 고치기' }));
    await user.type(screen.getByRole('textbox', { name: '1회차 1번째 문단' }), '덧붙임{Escape}');
    expect(screen.getByRole('button', { name: '1회차 1번째 문단 고치기' })).toHaveTextContent(
      /^첫 문단$/,
    );

    await user.click(screen.getByRole('button', { name: '저장하기' }));
    await user.click(screen.getByRole('button', { name: '이대로 시작하기' }));
    expect(onConfirm.mock.calls[0]?.[0][0]).toMatchObject({
      content: '첫 문단\n\n고친 문단\n\n셋째 문단',
    });
  });

  it('토스트의 되돌리기로 나누기 전으로 돌린다', async () => {
    const user = userEvent.setup();
    await openEditor(user);

    await user.click(screen.getByRole('button', { name: '1회차 1번째 문단 뒤에서 나누기' }));
    // 앞 테스트의 토스트가 남아 있을 수 있어 마지막 것을 누른다.
    const undo = (await screen.findAllByRole('button', { name: '되돌리기' })).at(-1);
    if (undo) await user.click(undo);

    expect(editorItems()).toHaveLength(2);
  });

  it('취소하면 나눈 것을 버리고 회차 목록으로 돌아간다', async () => {
    const user = userEvent.setup();
    await openEditor(user);

    await user.click(screen.getByRole('button', { name: '1회차 1번째 문단 뒤에서 나누기' }));
    await user.click(screen.getByRole('button', { name: '취소하기' }));

    expect(cardTitles()).toEqual(['1회차 고려시대', '2회차 조선시대']);
  });

  it('구분선 칩에서 제목을 고치고, 비우면 저장하지 않는다', async () => {
    const user = userEvent.setup();
    const { onConfirm } = await openEditor(user);

    await user.click(screen.getByRole('button', { name: '2회차 제목 고치기' }));
    const field = screen.getByRole('textbox', { name: '2회차 제목' });
    expect(field).toHaveFocus();
    await user.clear(field);
    await user.keyboard('{Enter}');
    // 빈 제목은 저장하지 않고 칸을 그대로 둔다(#110 규칙).
    expect(field).toHaveAttribute('aria-invalid', 'true');

    await user.type(field, '조선 전기{Enter}');
    expect(screen.getByRole('button', { name: '2회차 제목 고치기' })).toHaveTextContent(
      '2회차 | 조선 전기',
    );
    expect(editorItems()[1]).toContain('조선 전기');

    await user.click(screen.getByRole('button', { name: '저장하기' }));
    await user.click(screen.getByRole('button', { name: '이대로 시작하기' }));
    expect(onConfirm.mock.calls[0]?.[0][1]).toMatchObject({ title: '조선 전기' });
  });

  it('글자를 고치는 중에는 나누기 안내를 숨긴다', async () => {
    const user = userEvent.setup();
    await openEditor(user);

    expect(screen.getByText('문단 사이를 누르면 여기서 회차를 나눠요')).toBeVisible();
    await user.click(screen.getByRole('button', { name: '1회차 1번째 문단 고치기' }));
    expect(screen.queryByText('문단 사이를 누르면 여기서 회차를 나눠요')).toBeNull();
    expect(screen.getByText('문단을 누르면 글자를 고칠 수 있어요')).toBeVisible();
  });

  it('1,800자를 넘는 회차는 빨갛게 알리고 저장을 막는다', async () => {
    const user = userEvent.setup();
    render(
      <DraftReview
        draft={{
          ...draft,
          sections: [{ ...draft.sections[0], content: '가'.repeat(1820), charCount: 1820 }],
        }}
      />,
    );
    await user.click(screen.getByRole('button', { name: '1회차 더보기' }));
    await user.click(screen.getByRole('menuitem', { name: '직접 내용 수정하기' }));

    expect(screen.getByText(/1800자까지만 나눌 수 있어요\./)).toHaveTextContent('1,820 / 1,800자');
    expect(screen.getByRole('button', { name: '저장하기' })).toBeDisabled();
  });
});

describe('DraftReview 순서 바꾸기', () => {
  it('⋯ 버튼에서 Alt+위·아래 화살표로 옮기면 번호가 다시 매겨지고 확정에 그 순서로 보낸다', async () => {
    const user = userEvent.setup();
    const { onConfirm } = renderReview();

    // Figma 메뉴에 없는 항목은 두지 않는다.
    await user.click(screen.getByRole('button', { name: '1회차 더보기' }));
    expect(screen.queryByRole('menuitem', { name: /옮기기/ })).toBeNull();
    await user.keyboard('{Escape}');

    screen.getByRole('button', { name: '1회차 더보기' }).focus();
    await user.keyboard('{Alt>}{ArrowUp}{/Alt}');
    expect(cardTitles()).toEqual(['1회차 고려시대', '2회차 조선시대']);

    await user.keyboard('{Alt>}{ArrowDown}{/Alt}');
    expect(cardTitles()).toEqual(['1회차 조선시대', '2회차 고려시대']);
    expect(screen.getByRole('button', { name: '2회차 더보기' })).toHaveFocus();
    expect(screen.getByText('2회차로 옮겼어요')).toBeInTheDocument();
    expect(screen.queryByRole('menu')).toBeNull();

    await user.click(screen.getByRole('button', { name: '이대로 시작하기' }));
    expect(onConfirm.mock.calls[0]?.[0].map((item: { title: string }) => item.title)).toEqual([
      '조선시대',
      '고려시대',
    ]);
  });
});
