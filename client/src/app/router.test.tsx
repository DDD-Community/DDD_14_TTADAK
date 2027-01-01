import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { createMemoryHistory, RouterProvider } from '@tanstack/react-router';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import type { ReactNode } from 'react';
import { afterEach, describe, expect, it, onTestFinished, vi } from 'vitest';

import { createAppRouter } from '@/app/router';
import { setupAuthSession, useAuthStore } from '@/features/auth';
import { getLoginMockHandler } from '@/shared/api/generated/auth/auth.msw';
import { getGetMyProfileMockHandler } from '@/shared/api/generated/member/member.msw';
import { server } from '@/test/server';
import { markTutorialSeen } from '@/shared/lib/tutorialSeen';

const homeState = vi.hoisted(() => ({ shouldThrow: false }));

vi.mock('@/pages/home/HomePage', () => ({
  HomePage: () => {
    if (homeState.shouldThrow) throw new Error('홈 렌더링 실패');
    return <h1>타닥</h1>;
  },
}));

// Google 버튼은 실제로는 Google 스크립트가 그리는 iframe이라, ID 토큰만 넘기는 버튼으로 바꾼다.
vi.mock('@react-oauth/google', () => ({
  GoogleOAuthProvider: ({ children }: { children: ReactNode }) => children,
  GoogleLogin: ({ onSuccess }: { onSuccess: (response: { credential?: string }) => void }) => (
    <button onClick={() => onSuccess({ credential: 'id-token' })}>Google 로그인</button>
  ),
}));

const signIn = () => {
  useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
  server.use(getGetMyProfileMockHandler({ memberId: 1 }));
};

const renderAt = (path: string) => {
  // 테스트끼리 Query 캐시가 섞이지 않게 매번 새로 만든다.
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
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

afterEach(() => {
  homeState.shouldThrow = false;
  useAuthStore.getState().clearTokens();
});

describe('router', () => {
  it('로그인했으면 /home 경로에서 내 자료 화면을 보여 준다', async () => {
    signIn();
    renderAt('/home');

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
  });

  it('로그인하지 않았으면 / 경로에서 시작 화면을 보여 준다', async () => {
    const router = renderAt('/');

    expect(
      await screen.findByRole('heading', { name: '내 자료로 노트 만들기' }),
    ).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/');
  });

  it('로그인했으면 / 경로에서 내 자료(/home)로 보낸다', async () => {
    signIn();
    const router = renderAt('/');

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/home');
  });

  it('시작 화면에서 샘플로 체험하기를 누르면 로그인 없이 샘플 따라 쓰기를 연다', async () => {
    const user = userEvent.setup();
    // 처음 안내가 떠 있으면 뒤 화면이 예시 판이라 샘플 회차 제목이 보이지 않는다
    markTutorialSeen('sample-trace');
    const router = renderAt('/');

    await user.click(await screen.findByRole('link', { name: '샘플로 체험하기' }));

    expect(await screen.findByRole('heading', { name: /기억의 3단계/ })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/sample/trace');
  });

  it('시작 화면에서 내 자료로 시작하기를 누르면 로그인 뒤 자료 넣기로 돌아오게 한다', async () => {
    const user = userEvent.setup();
    const router = renderAt('/');

    await user.click(await screen.findByRole('link', { name: '내 자료로 시작하기' }));

    expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
    expect(router.state.location.search).toEqual({ redirect: '/upload' });
  });

  it('없는 경로에서 404 화면을 보여 주고, 홈으로 돌아갈 수 있다', async () => {
    signIn();
    const user = userEvent.setup();
    const router = renderAt('/no-such-page');

    expect(
      await screen.findByRole('heading', { name: '페이지를 찾을 수 없어요' }),
    ).toBeInTheDocument();

    await user.click(screen.getByRole('link', { name: '홈으로 가기' }));

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/home');
  });

  it('따라 쓰기 주소의 자료·회차 id가 숫자면 따라 쓰기를 연다', async () => {
    signIn();
    server.use(http.post('*/sections/:sectionId/study-records', () => new Promise(() => {})));
    renderAt('/materials/1/sections/2/trace');

    expect(await screen.findByText('따라 쓰기를 여는 중')).toBeInTheDocument();
    expect(
      screen.queryByRole('heading', { name: '페이지를 찾을 수 없어요' }),
    ).not.toBeInTheDocument();
  });

  it.each(['/materials/abc/sections/2/trace', '/materials/1/sections/abc/trace'])(
    '따라 쓰기 주소 %s처럼 id가 숫자가 아니면 404 화면을 보여 준다',
    async (path) => {
      signIn();
      renderAt(path);

      expect(
        await screen.findByRole('heading', { name: '페이지를 찾을 수 없어요' }),
      ).toBeInTheDocument();
    },
  );

  it('화면에서 에러가 나면 에러 화면을 보여 주고, 다시 시도하면 화면을 다시 그린다', async () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    vi.spyOn(console, 'warn').mockImplementation(() => {});
    signIn();
    homeState.shouldThrow = true;
    const user = userEvent.setup();
    renderAt('/home');

    expect(await screen.findByRole('heading', { name: '문제가 생겼어요' })).toBeInTheDocument();

    homeState.shouldThrow = false;
    await user.click(screen.getByRole('button', { name: '다시 시도' }));

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
  });
});

describe('로그인 가드', () => {
  it('로그인하지 않았으면 원래 주소를 redirect에 담아 로그인 화면으로 보낸다', async () => {
    const router = renderAt('/home?tab=recent');

    expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/login');
    expect(router.state.location.search).toEqual({ redirect: '/home?tab=recent' });
  });

  it.each(['/upload', '/materials/1/split', '/materials/1/sections/2/trace'])(
    '로그인하지 않고 %s에 들어오면 원래 주소를 redirect에 담아 로그인 화면으로 보낸다',
    async (path) => {
      const router = renderAt(path);

      expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
      expect(router.state.location.pathname).toBe('/login');
      expect(router.state.location.search).toEqual({ redirect: path });
    },
  );

  it.each(['/upload', '/materials/1/split'])(
    '토큰이 만료되고 재발급도 거절되면 %s 대신 로그인 화면으로 보낸다',
    async (path) => {
      const teardown = setupAuthSession({ onSessionExpired: () => {} });
      onTestFinished(teardown);
      useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'revoked' });
      const reject = (code: string) => () =>
        HttpResponse.json(
          { result: 'ERROR', data: null, error: { status: 401, code, message: code } },
          { status: 401 },
        );
      server.use(
        http.get('*/members/me', reject('DEFAULT_UNAUTHENTICATED')),
        http.post('*/auth/reissue', reject('AUTH_INVALID_REFRESH_TOKEN')),
      );
      const router = renderAt(path);

      expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
      expect(router.state.location.search).toEqual({ redirect: path });
      expect(useAuthStore.getState().refreshToken).toBeNull();
    },
  );

  it('로그인하면 redirect의 원래 주소로 돌아간다', async () => {
    server.use(getLoginMockHandler({ accessToken: 'access', refreshToken: 'refresh' }));
    server.use(getGetMyProfileMockHandler({ memberId: 1 }));
    const user = userEvent.setup();
    const router = renderAt('/home?tab=recent');

    await user.click(await screen.findByRole('button', { name: 'Google 로그인' }));

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
    expect(router.state.location.href).toBe('/home?tab=recent');
  });

  it('redirect가 다른 출처를 가리키면 버리고 로그인 뒤 내 자료로 간다', async () => {
    server.use(getLoginMockHandler({ accessToken: 'access', refreshToken: 'refresh' }));
    server.use(getGetMyProfileMockHandler({ memberId: 1 }));
    const user = userEvent.setup();
    const router = renderAt('/login?redirect=%2F%2Fevil.example');

    await screen.findByRole('heading', { name: '로그인' });
    // 원래 search에 값이 남아 있어도 검증한 search에서는 지워져야 한다.
    expect(router.state.matches.at(-1)?.search).toMatchObject({ redirect: undefined });

    await user.click(await screen.findByRole('button', { name: 'Google 로그인' }));

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
    expect(router.state.location.href).toBe('/home');
  });

  it('로그인한 사용자가 /login에 들어오면 /home으로 보낸다', async () => {
    signIn();
    const router = renderAt('/login?redirect=%2Fupload');

    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();
    expect(router.state.location.href).toBe('/home');
  });

  it('/login에서 내 정보 확인이 실패하면 로그인 화면을 보여 준다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(http.get('*/members/me', () => HttpResponse.error()));
    const router = renderAt('/login');

    expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/login');
  });

  it('토큰이 있는데 내 정보 확인이 서버 오류로 실패하면 에러 화면을 보여 준다', async () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    vi.spyOn(console, 'warn').mockImplementation(() => {});
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(
      http.get('*/members/me', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { status: 500, code: 'DEFAULT_INTERNAL_SERVER_ERROR', message: '서버 오류' },
          },
          { status: 500 },
        ),
      ),
    );
    const router = renderAt('/home');

    expect(await screen.findByRole('heading', { name: '문제가 생겼어요' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/home');
  });

  it('보던 중 토큰이 지워지고 라우트를 다시 검사하면 지금 주소를 담아 로그인 화면으로 보낸다', async () => {
    signIn();
    const router = renderAt('/home?tab=recent');
    expect(await screen.findByRole('heading', { name: '타닥' })).toBeInTheDocument();

    // 세션 만료 때 App.tsx의 onSessionExpired가 하는 일.
    useAuthStore.getState().clearTokens();
    await router.invalidate();

    await waitFor(() => expect(router.state.location.pathname).toBe('/login'));
    expect(router.state.location.search).toEqual({ redirect: '/home?tab=recent' });
  });
});
