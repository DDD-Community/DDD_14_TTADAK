import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { Header, type HeaderNavItem } from '@/shared/ui/Header';

const TABS: HeaderNavItem[] = [{ key: 'materials', label: '내 자료', href: '/materials' }];

describe('Header', () => {
  it('탭을 넘기지 않으면 로고와 로그인 버튼만 보여 준다', async () => {
    const onLoginClick = vi.fn();
    render(<Header loggedIn={false} onLoginClick={onLoginClick} />);

    expect(screen.getByRole('link', { name: '타닥 홈' })).toBeInTheDocument();
    expect(screen.queryByRole('navigation')).not.toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: '로그인' }));

    expect(onLoginClick).toHaveBeenCalledTimes(1);
  });

  it('넘긴 탭과 로그아웃 버튼을 보여 주고, active 탭은 aria-current로 표시한다', async () => {
    const onLogoutClick = vi.fn();
    render(
      <Header
        loggedIn
        tabs={[...TABS, { key: 'quiz', label: '퀴즈', href: '/quiz', active: true }]}
        onLogoutClick={onLogoutClick}
      />,
    );

    expect(screen.getByRole('link', { name: '내 자료' })).toHaveAttribute('href', '/materials');
    expect(screen.getByRole('link', { name: '내 자료' })).not.toHaveAttribute('aria-current');
    expect(screen.getByRole('link', { name: '퀴즈' })).toHaveAttribute('aria-current', 'page');
    expect(screen.queryByRole('button', { name: '로그인' })).not.toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: '로그아웃' }));
    expect(onLogoutClick).toHaveBeenCalledTimes(1);
  });

  it('renderLink로 링크 요소를 바꿀 수 있다', () => {
    render(
      <Header
        loggedIn
        tabs={TABS}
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
