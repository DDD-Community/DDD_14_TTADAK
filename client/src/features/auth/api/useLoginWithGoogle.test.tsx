import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { act, renderHook, waitFor } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import type { ReactNode } from 'react';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { useLoginWithGoogle } from '@/features/auth/api/useLoginWithGoogle';
import { useAuthStore } from '@/features/auth/store/authStore';
import { getLoginMockHandler } from '@/shared/api/generated/auth/auth.msw';
import { server } from '@/test/server';

const url = (path: string) => `${import.meta.env.VITE_API_BASE_URL}${path}`;

let queryClient: QueryClient;
const wrapper = ({ children }: { children: ReactNode }) => (
  <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
);

beforeEach(() => {
  queryClient = new QueryClient({ defaultOptions: { mutations: { retry: false } } });
});

afterEach(() => useAuthStore.getState().clearTokens());

describe('useLoginWithGoogle', () => {
  it('Google ID 토큰으로 로그인하고 받은 토큰을 저장하고, 이전 캐시를 비운다', async () => {
    queryClient.setQueryData(['previous-user'], 'data');
    let body: unknown;
    server.use(
      http.post(url('/auth/login'), async ({ request }) => {
        body = await request.json();
      }),
      getLoginMockHandler({ accessToken: 'access', refreshToken: 'refresh' }),
    );
    const { result } = renderHook(() => useLoginWithGoogle(), { wrapper });

    act(() => result.current.loginWithIdToken('id-token'));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(body).toEqual({ provider: 'GOOGLE', idToken: 'id-token' });
    expect(useAuthStore.getState()).toMatchObject({
      accessToken: 'access',
      refreshToken: 'refresh',
    });
    expect(queryClient.getQueryData(['previous-user'])).toBeUndefined();
  });

  it('ID 토큰을 확인하지 못하면 토큰을 저장하지 않고 AUTH_INVALID_SOCIAL_TOKEN 오류를 준다', async () => {
    server.use(
      http.post(url('/auth/login'), () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: {
              status: 401,
              code: 'AUTH_INVALID_SOCIAL_TOKEN',
              message: '로그인 정보를 확인하지 못했습니다.',
            },
          },
          { status: 401 },
        ),
      ),
    );
    const { result } = renderHook(() => useLoginWithGoogle(), { wrapper });

    act(() => result.current.loginWithIdToken('id-token'));

    await waitFor(() => expect(result.current.isError).toBe(true));
    expect(result.current.error).toMatchObject({ code: 'AUTH_INVALID_SOCIAL_TOKEN' });
    expect(useAuthStore.getState().accessToken).toBeNull();
  });
});
