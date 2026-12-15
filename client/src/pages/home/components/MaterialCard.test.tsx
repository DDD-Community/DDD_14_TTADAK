import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { MaterialCard } from '@/pages/home/components/MaterialCard';

describe('MaterialCard', () => {
  it('받은 요소를 각 자리에 그린다', () => {
    render(
      <MaterialCard
        title="한국사_핵심정리"
        meta="4회차 · 12,400자"
        progressStartLabel="4회차 중 1회차 완료"
        progressEndLabel="2시간 전"
        action={<button type="button">이어서 하기</button>}
        menu={<button type="button">더보기</button>}
      />,
    );

    expect(screen.getByRole('heading', { name: '한국사_핵심정리' })).toBeInTheDocument();
    expect(screen.getByText('4회차 · 12,400자')).toBeInTheDocument();
    expect(screen.getByText('4회차 중 1회차 완료')).toBeInTheDocument();
    expect(screen.getByText('2시간 전')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: '이어서 하기' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: '더보기' })).toBeInTheDocument();
  });

  it('카드를 누르면 고르고, 안의 버튼을 누른 것은 고르기로 치지 않는다', async () => {
    const user = userEvent.setup();
    const onSelect = vi.fn();
    render(
      <MaterialCard
        title="한국사_핵심정리"
        meta="4회차 · 12,400자"
        action={<button type="button">이어서 하기</button>}
        onSelect={onSelect}
      />,
    );

    await user.click(screen.getByRole('button', { name: '이어서 하기' }));
    expect(onSelect).not.toHaveBeenCalled();

    await user.click(screen.getByText('4회차 · 12,400자'));
    expect(onSelect).toHaveBeenCalledOnce();
  });
});
