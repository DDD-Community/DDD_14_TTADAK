import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { createMemoryHistory, RouterProvider } from '@tanstack/react-router';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { createAppRouter } from '@/app/router';

const homeState = vi.hoisted(() => ({ shouldThrow: false }));

vi.mock('@/pages/home/HomePage', () => ({
  HomePage: () => {
    if (homeState.shouldThrow) throw new Error('홈 렌더링 실패');
    return <h1>타닥</h1>;
  },
}));

const renderAt = (path: string) => {
  // 테스트끼리 Query 캐시가 섞이지 않게 매번 새로 만든다.
  const queryClient = new QueryClient();
  const router = createAppRouter({
    history: createMemoryHistory({ initialEntries: [path] }),
    queryClient,
  });
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  );
  return router;
};

describe('router', () => {
  it('/ 경로에서 홈 화면을 보여 준다', async () => {
    homeState.shouldThrow = false;
    renderAt('/');

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
  });

  it('없는 경로에서 404 화면을 보여 주고, 홈으로 돌아갈 수 있다', async () => {
    homeState.shouldThrow = false;
    const user = userEvent.setup();
    const router = renderAt('/no-such-page');

    expect(
      await screen.findByRole('heading', { name: '페이지를 찾을 수 없어요' }),
    ).toBeInTheDocument();

    await user.click(screen.getByRole('link', { name: '홈으로 가기' }));

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/');
  });

  it('화면에서 에러가 나면 에러 화면을 보여 주고, 다시 시도하면 화면을 다시 그린다', async () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    vi.spyOn(console, 'warn').mockImplementation(() => {});
    homeState.shouldThrow = true;
    const user = userEvent.setup();
    renderAt('/');

    expect(await screen.findByRole('heading', { name: '문제가 생겼어요' })).toBeInTheDocument();

    homeState.shouldThrow = false;
    await user.click(screen.getByRole('button', { name: '다시 시도' }));

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
  });

  it.each(['abc', '0', '1.5'])(
    '회차 나누기 경로의 자료 id가 1 이상의 정수가 아니면(%s) 404 화면을 보여 준다',
    async (id) => {
      homeState.shouldThrow = false;
      renderAt(`/materials/${id}/split`);

      expect(
        await screen.findByRole('heading', { name: '페이지를 찾을 수 없어요' }),
      ).toBeInTheDocument();
    },
  );
});
