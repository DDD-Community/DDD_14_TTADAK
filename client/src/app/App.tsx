import { QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { RouterProvider } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';

import { router } from '@/app/router';
import { queryClient } from '@/shared/lib/query-client';
import { DialogHost, Toaster } from '@/shared/ui';

// 공통 UI 확인용 임시 페이지(#62). local에서만 /?preview=ui 로 열고, prod 빌드에는 들어가지 않는다.
// 라우트 트리에 넣으면 prod에도 경로가 생기므로 라우터 밖에서 고른다.
const UiPreviewPage =
  import.meta.env.VITE_APP_ENV === 'local' &&
  new URLSearchParams(window.location.search).get('preview') === 'ui'
    ? lazy(() =>
        import('@/pages/ui-preview/UiPreviewPage').then((m) => ({ default: m.UiPreviewPage })),
      )
    : null;

/** 앱 루트. 전역 Provider를 두고 라우터를 렌더링한다. */
export const App = () => (
  <QueryClientProvider client={queryClient}>
    {UiPreviewPage ? (
      <Suspense>
        <UiPreviewPage />
      </Suspense>
    ) : (
      <RouterProvider router={router} />
    )}
    <DialogHost />
    <Toaster />
    <ReactQueryDevtools initialIsOpen={false} />
  </QueryClientProvider>
);
