import { QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { RouterProvider } from '@tanstack/react-router';

import { router } from '@/app/router';
import { queryClient } from '@/shared/lib/query-client';

/** 앱 루트. 전역 Provider를 두고 라우터를 렌더링한다. */
export const App = () => (
  <QueryClientProvider client={queryClient}>
    <RouterProvider router={router} />
    <ReactQueryDevtools initialIsOpen={false} />
  </QueryClientProvider>
);
