import { useMutation, useQueryClient } from '@tanstack/react-query';

import { requireTokens } from '@/features/auth/api/tokens';
import { type AuthTokens, useAuthStore } from '@/features/auth/store/authStore';
import type { ApiRequestError } from '@/shared/api/error';
import { login } from '@/shared/api/generated/auth/auth';

/**
 * Google ID 토큰으로 로그인하고 받은 토큰을 저장한다. 이전 Query 캐시는 비운다.
 * 처음 온 Google 계정은 서버가 바로 가입시킨다. ID 토큰을 확인하지 못하면 `error.code`가 `AUTH_INVALID_SOCIAL_TOKEN`이다.
 */
export const useLoginWithGoogle = () => {
  const queryClient = useQueryClient();
  const setTokens = useAuthStore((state) => state.setTokens);
  const mutation = useMutation<AuthTokens, ApiRequestError, string>({
    mutationFn: async (idToken: string) =>
      requireTokens(await login({ provider: 'GOOGLE', idToken })),
    onSuccess: (tokens) => {
      // 다른 계정의 캐시가 남아 있으면 새 사용자에게 보일 수 있다.
      queryClient.clear();
      setTokens(tokens);
    },
  });

  return { ...mutation, loginWithIdToken: mutation.mutate };
};
