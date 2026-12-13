import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { afterEach, describe, expect, it } from 'vitest';

import { useAuthStore } from '@/features/auth';
import { HomePage } from '@/pages/home/HomePage';
import { getLogoutMockHandler } from '@/shared/api/generated/auth/auth.msw';
import { server } from '@/test/server';

// pages는 app의 라우터를 쓸 수 없어, 홈과 로그인 자리만 있는 라우터를 만든다.
const renderHome = () => {
  useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
  const rootRoute = createRootRoute();
  const router = createRouter({
    routeTree: rootRoute.addChildren([
      createRoute({ getParentRoute: () => rootRoute, path: '/', component: HomePage }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/login',
        component: () => <h1>로그인</h1>,
      }),
    ]),
    history: createMemoryHistory({ initialEntries: ['/'] }),
  });
  render(
    <QueryClientProvider client={new QueryClient()}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  );
  return router;
};

afterEach(() => {
  useAuthStore.getState().clearTokens();
});

describe('HomePage', () => {
  it('서비스 이름을 보여 준다', async () => {
    renderHome();

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
  });

  it('로그아웃하면 토큰을 지우고 로그인 화면으로 간다', async () => {
    server.use(getLogoutMockHandler());
    const user = userEvent.setup();
    const router = renderHome();

    await user.click(await screen.findByRole('button', { name: '로그아웃' }));

    expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/login');
    expect(useAuthStore.getState().refreshToken).toBeNull();
  });

  it('로그아웃 요청이 실패해도 토큰을 지우고 로그인 화면으로 간다', async () => {
    server.use(
      http.post('*/auth/logout', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { status: 500, code: 'DEFAULT_INTERNAL_ERROR', message: '서버 오류' },
          },
          { status: 500 },
        ),
      ),
    );
    const user = userEvent.setup();
    const router = renderHome();

    await user.click(await screen.findByRole('button', { name: '로그아웃' }));

    expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/login');
    expect(useAuthStore.getState().refreshToken).toBeNull();
  });
});
