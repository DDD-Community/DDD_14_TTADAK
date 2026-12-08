import { QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { lazy, Suspense } from 'react';

import { HomePage } from '@/pages/home/HomePage';
import { queryClient } from '@/shared/lib/query-client';
import { Toaster } from '@/shared/ui';

// 공통 UI 확인용 임시 페이지(#62). local에서만 /?preview=ui 로 열고, prod 빌드에는 들어가지 않는다.
// 라우터(#61)가 들어오면 개발 전용 라우트로 옮긴다.
const UiPreviewPage =
  import.meta.env.VITE_APP_ENV === 'local' &&
  new URLSearchParams(window.location.search).get('preview') === 'ui'
    ? lazy(() =>
        import('@/pages/ui-preview/UiPreviewPage').then((m) => ({ default: m.UiPreviewPage })),
      )
    : null;

/** 앱 루트. 전역 Provider를 두고 페이지를 렌더링한다. */
export const App = () => (
  <QueryClientProvider client={queryClient}>
    {UiPreviewPage ? (
      <Suspense>
        <UiPreviewPage />
      </Suspense>
    ) : (
      <HomePage />
    )}
    <Toaster />
    <ReactQueryDevtools initialIsOpen={false} />
  </QueryClientProvider>
);
