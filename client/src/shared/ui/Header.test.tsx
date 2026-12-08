import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { Header } from '@/shared/ui/Header';

describe('Header', () => {
  it('로그인 전에는 로고와 로그인 버튼만 보여 준다', async () => {
    const onLoginClick = vi.fn();
    render(<Header user={null} onLoginClick={onLoginClick} />);

    expect(screen.getByRole('link', { name: '타닥 홈' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: '내 자료' })).not.toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: '로그인' }));

    expect(onLoginClick).toHaveBeenCalledTimes(1);
  });

  it('로그인 후에는 내 자료 탭과 프로필 버튼을 보여 주고 지금 화면을 표시한다', () => {
    render(<Header user={{ nickname: '따닥' }} myMaterialsActive myMaterialsHref="/materials" />);

    const tab = screen.getByRole('link', { name: '내 자료' });
    expect(tab).toHaveAttribute('href', '/materials');
    expect(tab).toHaveAttribute('aria-current', 'page');
    expect(screen.getByRole('button', { name: /내 계정/ })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: '로그인' })).not.toBeInTheDocument();
  });

  it('renderLink로 링크 요소를 바꿀 수 있다', () => {
    render(
      <Header
        user={{ nickname: '따닥' }}
        renderLink={({ children, ...props }) => (
          <a {...props} data-router="true">
            {children}
          </a>
        )}
      />,
    );

    expect(screen.getByRole('link', { name: '내 자료' })).toHaveAttribute('data-router', 'true');
  });
});
