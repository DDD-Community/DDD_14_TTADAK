import { QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { RouterProvider } from '@tanstack/react-router';

import { router } from '@/app/router';
import { setupAuthSession } from '@/features/auth';
import { queryClient } from '@/shared/lib/query-client';

// 리프레시 토큰이 무효하면 이전 사용자의 캐시를 지우고 현재 라우트를 다시 검사한다.
// 토큰이 이미 지워졌으므로 로그인이 필요한 화면이면 가드가 지금 주소를 redirect에 담아 로그인 화면으로 보낸다.
const teardownAuthSession = setupAuthSession({
  onSessionExpired: () => {
    queryClient.clear();
    void router.invalidate();
  },
});
// 개발 중 이 파일이 다시 실행될 때 인터셉터가 겹쳐 붙지 않게 한다.
import.meta.hot?.dispose(teardownAuthSession);

/** 앱 루트. 전역 Provider를 두고 라우터를 렌더링한다. */
export const App = () => (
  <QueryClientProvider client={queryClient}>
    <RouterProvider router={router} />
    <ReactQueryDevtools initialIsOpen={false} />
  </QueryClientProvider>
);
