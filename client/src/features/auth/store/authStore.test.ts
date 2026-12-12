import { afterEach, describe, expect, it } from 'vitest';

import { AUTH_STORAGE_KEY, useAuthStore } from '@/features/auth/store/authStore';

afterEach(() => {
  useAuthStore.getState().clearTokens();
  localStorage.clear();
});

describe('useAuthStore', () => {
  it('토큰을 저장하고 localStorage에 남긴다', () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });

    expect(useAuthStore.getState()).toMatchObject({
      accessToken: 'access',
      refreshToken: 'refresh',
    });
    expect(JSON.parse(localStorage.getItem(AUTH_STORAGE_KEY) ?? '{}')).toMatchObject({
      state: { accessToken: 'access', refreshToken: 'refresh' },
    });
  });

  it('토큰을 지우면 둘 다 null이 된다', () => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });

    useAuthStore.getState().clearTokens();

    expect(useAuthStore.getState()).toMatchObject({ accessToken: null, refreshToken: null });
  });
});
