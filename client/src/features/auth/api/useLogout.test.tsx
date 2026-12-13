import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { act, renderHook, waitFor } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import type { ReactNode } from 'react';
import { describe, expect, it } from 'vitest';

import { useLogout } from '@/features/auth/api/useLogout';
import { useAuthStore } from '@/features/auth/store/authStore';
import { getLogoutMockHandler } from '@/shared/api/generated/auth/auth.msw';
import { server } from '@/test/server';

const url = (path: string) => `${import.meta.env.VITE_API_BASE_URL}${path}`;

const renderUseLogout = () => {
  const queryClient = new QueryClient({ defaultOptions: { mutations: { retry: false } } });
  queryClient.setQueryData(['cached'], 'data');
  const wrapper = ({ children }: { children: ReactNode }) => (
    <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  );
  return { queryClient, ...renderHook(() => useLogout(), { wrapper }) };
};

describe('useLogout', () => {
  it('로그아웃하면 토큰과 Query 캐시를 지운다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(getLogoutMockHandler());
    const { result, queryClient } = renderUseLogout();

    act(() => result.current.logout());

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(useAuthStore.getState()).toMatchObject({ accessToken: null, refreshToken: null });
    expect(queryClient.getQueryData(['cached'])).toBeUndefined();
  });

  it('서버 로그아웃이 실패해도 이 기기에서는 로그아웃한다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(http.post(url('/auth/logout'), () => HttpResponse.error()));
    const { result } = renderUseLogout();

    act(() => result.current.logout());

    await waitFor(() => expect(result.current.isError).toBe(true));
    expect(useAuthStore.getState()).toMatchObject({ accessToken: null, refreshToken: null });
  });
});
