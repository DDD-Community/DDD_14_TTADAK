import type { QueryClient } from '@tanstack/react-query';
import { createRootRouteWithContext } from '@tanstack/react-router';

import { NotFoundPage } from '@/pages/not-found/NotFoundPage';
import { RootError } from '@/routes/-components/RootError';
import { RootLayout } from '@/routes/-components/RootLayout';

/** 모든 라우트의 beforeLoad·loader가 받는 context. 값은 `app/router.ts`에서 넣는다. */
export interface RouterContext {
  queryClient: QueryClient;
}

export const Route = createRootRouteWithContext<RouterContext>()({
  component: RootLayout,
  notFoundComponent: NotFoundPage,
  errorComponent: RootError,
});
