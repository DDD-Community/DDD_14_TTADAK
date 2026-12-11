import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { HomePage } from '@/pages/home/HomePage';

describe('HomePage', () => {
  it('내 자료 제목과 자료 카드를 보여 준다', () => {
    render(<HomePage sort="RECENTLY_STUDIED" onSortChange={() => {}} />);

    expect(screen.getByRole('heading', { level: 1, name: '내 자료' })).toBeInTheDocument();
    expect(
      screen.getByRole('heading', { level: 2, name: '🌻 한국사_핵심정리' }),
    ).toBeInTheDocument();
  });

  it('처리 중 카드의 버튼은 누를 수 없다', () => {
    render(<HomePage sort="RECENTLY_STUDIED" onSortChange={() => {}} />);

    expect(screen.getByRole('button', { name: '나누는 중' })).toBeDisabled();
  });

  it('정렬을 바꾸면 알린다', async () => {
    const user = userEvent.setup();
    const onSortChange = vi.fn();
    render(<HomePage sort="RECENTLY_STUDIED" onSortChange={onSortChange} />);

    await user.click(screen.getByRole('button', { name: '정렬: 최근 학습 순' }));
    await user.click(screen.getByRole('menuitemradio', { name: '최근 추가 순' }));

    expect(onSortChange).toHaveBeenCalledWith('RECENTLY_ADDED');
  });
});
