import { QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { RouterProvider } from '@tanstack/react-router';

import { router } from '@/app/router';
import { setupAuthSession } from '@/features/auth';
import { queryClient } from '@/shared/lib/query-client';

// 리프레시 토큰이 무효하면 이전 사용자의 캐시를 지우고 로그인 화면으로 보낸다.
const teardownAuthSession = setupAuthSession({
  onSessionExpired: () => {
    queryClient.clear();
    void router.navigate({ to: '/login' });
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
