import { QueryClient } from '@tanstack/react-query';
import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { ensureSignedIn } from '@/features/auth/api/ensureSignedIn';
import { setupAuthSession } from '@/features/auth/api/session';
import { AUTH_STORAGE_KEY, useAuthStore } from '@/features/auth/store/authStore';
import { ApiRequestError } from '@/shared/api/error';
import { getGetMyProfileQueryKey } from '@/shared/api/generated/member/member';
import { server } from '@/test/server';

const url = (path: string) => `${import.meta.env.VITE_API_BASE_URL}${path}`;
const success = (data: unknown) => HttpResponse.json({ result: 'SUCCESS', data, error: null });
const failure = (status: number, code: string) =>
  HttpResponse.json(
    { result: 'ERROR', data: null, error: { status, code, message: code } },
    { status },
  );

let teardown: () => void;
let queryClient: QueryClient;

beforeEach(() => {
  teardown = setupAuthSession({ onSessionExpired: vi.fn() });
  queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
});

afterEach(() => {
  teardown();
  useAuthStore.getState().clearTokens();
});

describe('ensureSignedIn', () => {
  it('저장된 토큰이 없으면 요청하지 않고 false를 돌려준다', async () => {
    // 핸들러가 없으므로 요청하면 테스트가 실패한다.
    await expect(ensureSignedIn(queryClient)).resolves.toBe(false);
  });

  it('다른 탭에서 로그인했으면 저장소의 토큰으로 내 정보를 확인한다', async () => {
    localStorage.setItem(
      AUTH_STORAGE_KEY,
      JSON.stringify({ state: { accessToken: 'access', refreshToken: 'refresh' }, version: 0 }),
    );
    server.use(http.get(url('/members/me'), () => success({ memberId: 1 })));

    await expect(ensureSignedIn(queryClient)).resolves.toBe(true);
  });

  it('내 정보를 받으면 true를 돌려주고 캐시에 남긴다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    let requestCount = 0;
    server.use(
      http.get(url('/members/me'), () => {
        requestCount += 1;
        return success({ memberId: 1 });
      }),
    );

    await expect(ensureSignedIn(queryClient)).resolves.toBe(true);
    await expect(ensureSignedIn(queryClient)).resolves.toBe(true);

    expect(requestCount).toBe(1);
    expect(queryClient.getQueryData(getGetMyProfileQueryKey())).toEqual({ memberId: 1 });
  });

  it('재발급까지 실패해 토큰이 지워지면 false를 돌려준다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'revoked' });
    server.use(
      http.get(url('/members/me'), () => failure(401, 'DEFAULT_UNAUTHENTICATED')),
      http.post(url('/auth/reissue'), () => failure(401, 'AUTH_INVALID_REFRESH_TOKEN')),
    );

    await expect(ensureSignedIn(queryClient)).resolves.toBe(false);
  });

  it('토큰이 남은 채 실패하면(서버 오류 등) 에러를 그대로 던진다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(http.get(url('/members/me'), () => failure(500, 'DEFAULT_INTERNAL_SERVER_ERROR')));

    const error = await ensureSignedIn(queryClient).catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiRequestError);
    expect(error).toMatchObject({ status: 500 });
    expect(useAuthStore.getState().refreshToken).toBe('refresh');
  });
});
