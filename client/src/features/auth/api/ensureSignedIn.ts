import type { QueryClient } from '@tanstack/react-query';

import { useAuthStore } from '@/features/auth/store/authStore';
import { getGetMyProfileQueryOptions } from '@/shared/api/generated/member/member';

/**
 * 로그인 상태인지 확인한다. 라우트 가드(`beforeLoad`)에서 부른다.
 * 토큰이 없으면 요청 없이 false다. 있으면 내 정보를 캐시나 서버에서 확인한다(401이면 인터셉터가 재발급한다).
 * 실패한 뒤 토큰이 지워졌으면(재발급 무효, 다른 탭 로그아웃) false, 토큰이 남아 있으면 로그인과 무관한
 * 실패(서버·네트워크 오류)라 에러를 던져 에러 화면에서 다시 시도하게 한다.
 */
export const ensureSignedIn = async (queryClient: QueryClient) => {
  // 다른 탭에서 로그인·로그아웃했을 수 있어 저장소를 다시 읽는다.
  await useAuthStore.persist.rehydrate();
  if (!useAuthStore.getState().refreshToken) return false;

  try {
    await queryClient.ensureQueryData(getGetMyProfileQueryOptions());
    return true;
  } catch (error) {
    if (!useAuthStore.getState().refreshToken) return false;
    throw error;
  }
};
