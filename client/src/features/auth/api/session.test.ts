import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { setupAuthSession } from '@/features/auth/api/session';
import { AUTH_STORAGE_KEY, useAuthStore } from '@/features/auth/store/authStore';
import { api } from '@/shared/api/client';
import { ApiRequestError } from '@/shared/api/error';
import { login } from '@/shared/api/generated/auth/auth';
import { getMyProfile } from '@/shared/api/generated/member/member';
import { server } from '@/test/server';

const url = (path: string) => `${import.meta.env.VITE_API_BASE_URL}${path}`;
const success = (data: unknown) => HttpResponse.json({ result: 'SUCCESS', data, error: null });
const failure = (status: number, code: string) =>
  HttpResponse.json(
    { result: 'ERROR', data: null, error: { status, code, message: code } },
    { status },
  );

/** 액세스 토큰이 `valid`일 때만 내 정보를 주는 서버. */
const profileHandler = (valid: string) =>
  http.get(url('/members/me'), ({ request }) =>
    request.headers.get('Authorization') === `Bearer ${valid}`
      ? success({ memberId: 1 })
      : failure(401, 'DEFAULT_UNAUTHENTICATED'),
  );

/** 같은 localStorage를 쓰는 다른 탭이 토큰을 저장한 상황. 이 탭의 메모리 store는 모른다. */
const writeOtherTabTokens = (tokens: { accessToken: string | null; refreshToken: string | null }) =>
  localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify({ state: tokens, version: 0 }));

const onSessionExpired = vi.fn();
let teardown: () => void;

beforeEach(() => {
  teardown = setupAuthSession({ onSessionExpired });
});

afterEach(() => {
  teardown();
  useAuthStore.getState().clearTokens();
  onSessionExpired.mockReset();
});

describe('setupAuthSession', () => {
  it('액세스 토큰이 있으면 Authorization 헤더에 붙여 보낸다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(profileHandler('access'));

    await expect(getMyProfile()).resolves.toEqual({ memberId: 1 });
  });

  it('인증이 필요 없는 요청에도 Authorization 헤더를 붙인다(서버가 무시한다)', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'stale', refreshToken: 'refresh' });
    let authorization: string | null = 'not-called';
    server.use(
      http.post(url('/auth/login'), ({ request }) => {
        authorization = request.headers.get('Authorization');
        return success({ accessToken: 'a', refreshToken: 'r' });
      }),
    );

    await login({ provider: 'GOOGLE', idToken: 'id-token' });

    expect(authorization).toBe('Bearer stale');
  });

  it('다른 호스트로 가는 요청에는 Authorization 헤더를 붙이지 않는다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    let authorization: string | null = 'not-called';
    server.use(
      http.get('https://external.example.com/resource', ({ request }) => {
        authorization = request.headers.get('Authorization');
        // jsdom이 다른 origin 응답에 CORS 검사를 하므로 허용 헤더를 준다.
        return HttpResponse.json({}, { headers: { 'Access-Control-Allow-Origin': '*' } });
      }),
    );

    await api.get('https://external.example.com/resource');

    expect(authorization).toBeNull();
  });

  it('액세스 토큰 문제가 아닌 401(로그인 실패)은 재발급하지 않는다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    let reissueCount = 0;
    server.use(
      http.post(url('/auth/login'), () => failure(401, 'AUTH_INVALID_SOCIAL_TOKEN')),
      http.post(url('/auth/reissue'), () => {
        reissueCount += 1;
        return success({ accessToken: 'new-access', refreshToken: 'new-refresh' });
      }),
    );

    await expect(login({ provider: 'GOOGLE', idToken: 'bad' })).rejects.toMatchObject({
      code: 'AUTH_INVALID_SOCIAL_TOKEN',
    });
    expect(reissueCount).toBe(0);
  });

  it('401이면 토큰을 재발급해 저장하고 원래 요청을 다시 보낸다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    let reissueBody: unknown;
    server.use(
      profileHandler('new-access'),
      http.post(url('/auth/reissue'), async ({ request }) => {
        reissueBody = await request.json();
        return success({ accessToken: 'new-access', refreshToken: 'new-refresh' });
      }),
    );

    await expect(getMyProfile()).resolves.toEqual({ memberId: 1 });
    expect(reissueBody).toEqual({ refreshToken: 'refresh' });
    expect(useAuthStore.getState()).toMatchObject({
      accessToken: 'new-access',
      refreshToken: 'new-refresh',
    });
  });

  it('동시에 401이 나도 재발급은 한 번만 한다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    let reissueCount = 0;
    server.use(
      profileHandler('new-access'),
      http.post(url('/auth/reissue'), () => {
        reissueCount += 1;
        return success({ accessToken: 'new-access', refreshToken: 'new-refresh' });
      }),
    );

    await Promise.all([getMyProfile(), getMyProfile(), getMyProfile()]);

    expect(reissueCount).toBe(1);
  });

  it('재발급한 토큰으로도 401이면 다시 재발급하지 않고 실패한다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    let reissueCount = 0;
    server.use(
      profileHandler('never'),
      http.post(url('/auth/reissue'), () => {
        reissueCount += 1;
        return success({ accessToken: 'new-access', refreshToken: 'new-refresh' });
      }),
    );

    await expect(getMyProfile()).rejects.toMatchObject({ status: 401 });
    expect(reissueCount).toBe(1);
  });

  it('리프레시 토큰이 무효면 토큰을 지우고 세션 만료를 알린다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'revoked' });
    server.use(
      profileHandler('new-access'),
      http.post(url('/auth/reissue'), () => failure(401, 'AUTH_INVALID_REFRESH_TOKEN')),
    );

    const error = await getMyProfile().catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiRequestError);
    expect(error).toMatchObject({ status: 401, code: 'DEFAULT_UNAUTHENTICATED' });
    expect(useAuthStore.getState()).toMatchObject({ accessToken: null, refreshToken: null });
    expect(onSessionExpired).toHaveBeenCalledOnce();
  });

  it('다른 탭이 먼저 재발급했으면 저장된 새 토큰으로 다시 보내고 재발급하지 않는다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    writeOtherTabTokens({ accessToken: 'other-tab-access', refreshToken: 'other-tab-refresh' });
    server.use(
      profileHandler('other-tab-access'),
      http.post(url('/auth/reissue'), () => {
        throw new Error('재발급하면 안 된다');
      }),
    );

    await expect(getMyProfile()).resolves.toEqual({ memberId: 1 });
    expect(useAuthStore.getState().refreshToken).toBe('other-tab-refresh');
  });

  it('재발급 중 다른 탭이 토큰을 바꿔 무효가 나면 로그아웃하지 않고 새 토큰을 쓴다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    server.use(
      profileHandler('other-tab-access'),
      http.post(url('/auth/reissue'), () => {
        // 다른 탭이 같은 리프레시 토큰으로 먼저 재발급해 저장했다.
        writeOtherTabTokens({ accessToken: 'other-tab-access', refreshToken: 'other-tab-refresh' });
        return failure(401, 'AUTH_INVALID_REFRESH_TOKEN');
      }),
    );

    await expect(getMyProfile()).resolves.toEqual({ memberId: 1 });
    expect(useAuthStore.getState().refreshToken).toBe('other-tab-refresh');
    expect(onSessionExpired).not.toHaveBeenCalled();
  });

  it('다른 탭에서 로그아웃했으면 재발급하지 않고 세션 만료를 알린다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    writeOtherTabTokens({ accessToken: null, refreshToken: null });
    server.use(
      profileHandler('never'),
      http.post(url('/auth/reissue'), () => {
        throw new Error('재발급하면 안 된다');
      }),
    );

    await expect(getMyProfile()).rejects.toMatchObject({ status: 401 });
    expect(onSessionExpired).toHaveBeenCalledOnce();
  });

  it('재발급 중 다른 탭에서 로그아웃해 무효가 나면 세션 만료를 알린다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    server.use(
      profileHandler('never'),
      http.post(url('/auth/reissue'), () => {
        writeOtherTabTokens({ accessToken: null, refreshToken: null });
        return failure(401, 'AUTH_INVALID_REFRESH_TOKEN');
      }),
    );

    await expect(getMyProfile()).rejects.toMatchObject({ status: 401 });
    expect(onSessionExpired).toHaveBeenCalledOnce();
  });

  it('재발급이 끝난 뒤 늦게 온 401은 재발급 없이 지금 토큰으로 다시 보낸다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    let reissueCount = 0;
    let releaseLate: () => void = () => {};
    const lateGate = new Promise<void>((resolve) => {
      releaseLate = resolve;
    });
    let profileCalls = 0;
    server.use(
      http.get(url('/members/me'), async ({ request }) => {
        profileCalls += 1;
        // 첫 요청은 옛 토큰으로 보냈지만 401이 재발급이 끝난 뒤에 도착한다.
        if (profileCalls === 1) await lateGate;
        return request.headers.get('Authorization') === 'Bearer new-access'
          ? success({ memberId: 1 })
          : failure(401, 'DEFAULT_UNAUTHENTICATED');
      }),
      http.post(url('/auth/reissue'), () => {
        reissueCount += 1;
        return success({ accessToken: 'new-access', refreshToken: 'new-refresh' });
      }),
    );

    const late = getMyProfile();
    await getMyProfile();
    releaseLate();

    await expect(late).resolves.toEqual({ memberId: 1 });
    expect(reissueCount).toBe(1);
  });

  it('재발급 요청 자체가 액세스 토큰 문제로 401이어도 멈추지 않고 실패한다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    let reissueCount = 0;
    server.use(
      profileHandler('new-access'),
      http.post(url('/auth/reissue'), () => {
        reissueCount += 1;
        return failure(401, 'DEFAULT_UNAUTHENTICATED');
      }),
    );

    await expect(getMyProfile()).rejects.toMatchObject({ status: 401 });
    expect(reissueCount).toBe(1);
  });

  it('재발급이 네트워크 오류로 실패하면 토큰을 지우지 않는다', async () => {
    useAuthStore.getState().setTokens({ accessToken: 'expired', refreshToken: 'refresh' });
    server.use(
      profileHandler('new-access'),
      http.post(url('/auth/reissue'), () => HttpResponse.error()),
    );

    await expect(getMyProfile()).rejects.toMatchObject({ status: 401 });
    expect(useAuthStore.getState().refreshToken).toBe('refresh');
    expect(onSessionExpired).not.toHaveBeenCalled();
  });

  it('리프레시 토큰이 없으면 재발급하지 않고 그대로 실패한다', async () => {
    server.use(
      profileHandler('access'),
      http.post(url('/auth/reissue'), () => {
        throw new Error('재발급하면 안 된다');
      }),
    );

    await expect(getMyProfile()).rejects.toMatchObject({ status: 401 });
    expect(onSessionExpired).not.toHaveBeenCalled();
  });
});
