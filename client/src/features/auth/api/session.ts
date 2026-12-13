import { requireTokens } from '@/features/auth/api/tokens';
import { useAuthStore } from '@/features/auth/store/authStore';
import { registerAuthHandlers } from '@/shared/api/auth-interceptors';
import { isApiRequestError } from '@/shared/api/error';
import { reissueTokens } from '@/shared/api/generated/auth/auth';

interface SetupAuthSessionOptions {
  /**
   * 리프레시 토큰이 무효하거나 다른 탭에서 로그아웃해 다시 로그인해야 할 때 부른다.
   * 동시에 실패한 요청마다 불릴 수 있으니 여러 번 불려도 결과가 같아야 한다.
   */
  onSessionExpired: () => void;
}

/**
 * API 요청에 액세스 토큰을 붙이고, 401이면 토큰을 재발급해 다시 보낸다.
 * 앱 시작 때 한 번 부른다. 돌려준 함수로 해제한다.
 */
export const setupAuthSession = ({ onSessionExpired }: SetupAuthSessionOptions) => {
  // 동시에 401이 여러 번 나도 재발급은 한 번만 한다. 리프레시 토큰은 한 번 쓰면 바뀐다.
  let refreshing: Promise<string | null> | null = null;

  // 다른 탭이 같은 localStorage에 새 토큰을 저장했을 수 있어, 판단하기 전에 저장소를 다시 읽는다.
  const readTokens = async () => {
    await useAuthStore.persist.rehydrate();
    return useAuthStore.getState();
  };

  const reissue = async () => {
    const { refreshToken, setTokens } = useAuthStore.getState();
    if (!refreshToken) return null;
    try {
      const tokens = requireTokens(
        // 재발급 요청이 401이면 진행 중인 자기 자신을 기다리게 되므로 재발급 대상에서 뺀다.
        await reissueTokens({ refreshToken }, { authRetried: true }),
      );
      setTokens(tokens);
      return tokens.accessToken;
    } catch (error) {
      // 네트워크 오류 등은 리프레시 토큰이 아직 쓸 수 있을 수 있어 지우지 않는다.
      if (!isApiRequestError(error) || error.code !== 'AUTH_INVALID_REFRESH_TOKEN') return null;
      const current = await readTokens();
      // 다른 탭이 같은 리프레시 토큰으로 먼저 재발급했다. 그 탭이 저장한 토큰을 쓴다.
      if (current.refreshToken && current.refreshToken !== refreshToken) return current.accessToken;
      current.clearTokens();
      onSessionExpired();
      return null;
    }
  };

  return registerAuthHandlers({
    getAccessToken: () => useAuthStore.getState().accessToken,
    refreshAccessToken: async (failedToken) => {
      const { accessToken, refreshToken } = await readTokens();
      // 실패한 요청을 보낸 뒤 토큰이 이미 바뀌었다(재발급이 끝났거나 다른 탭이 바꿈). 재발급 없이 다시 보낸다.
      if (accessToken && accessToken !== failedToken) return accessToken;
      // 토큰을 실어 보냈는데 저장소가 비었다면 다른 탭에서 로그아웃했다.
      if (!refreshToken) {
        if (failedToken) onSessionExpired();
        return null;
      }
      refreshing ??= reissue().finally(() => {
        refreshing = null;
      });
      return refreshing;
    },
  });
};
