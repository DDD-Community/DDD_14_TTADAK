import { type MutateOptions, useMutation, useQueryClient } from '@tanstack/react-query';

import { useAuthStore } from '@/features/auth/store/authStore';
import type { ApiRequestError } from '@/shared/api/error';
import { logout } from '@/shared/api/generated/auth/auth';

/** 서버의 리프레시 토큰을 만료시키고, 성공 여부와 상관없이 이 기기의 토큰과 캐시를 지운다. */
export const useLogout = () => {
  const queryClient = useQueryClient();
  const clearTokens = useAuthStore((state) => state.clearTokens);
  const mutation = useMutation<void, ApiRequestError>({
    mutationFn: () => logout(),
    onSettled: () => {
      clearTokens();
      queryClient.clear();
    },
  });

  return {
    ...mutation,
    logout: (options?: MutateOptions<void, ApiRequestError>) => mutation.mutate(undefined, options),
  };
};
