import type { QueryClient } from '@tanstack/react-query';
import { createRouter } from '@tanstack/react-router';
import type { RouterHistory } from '@tanstack/react-router';

import { routeTree } from '@/routeTree.gen';
import { queryClient as appQueryClient } from '@/shared/lib/query-client';

interface CreateAppRouterOptions {
  /** 테스트에서 `createMemoryHistory`를 넣는다. 생략하면 브라우저 history를 쓴다. */
  history?: RouterHistory;
  /** 테스트에서 새 `QueryClient`를 넣어 캐시를 격리한다. 생략하면 앱 전역 인스턴스를 쓴다. */
  queryClient?: QueryClient;
}

export const createAppRouter = ({
  history,
  queryClient = appQueryClient,
}: CreateAppRouterOptions = {}) =>
  createRouter({
    routeTree,
    history,
    context: { queryClient },
    // 링크에 마우스를 올리면 다음 화면의 코드와 loader를 미리 받는다.
    defaultPreload: 'intent',
    // 캐시는 TanStack Query가 맡는다. 라우터는 preload할 때마다 loader를 다시 불러 Query 캐시를 확인한다.
    defaultPreloadStaleTime: 0,
    scrollRestoration: true,
  });

export const router = createAppRouter();

// Link의 to, useParams, useSearch 등에 라우트 타입을 알려 준다.
declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router;
  }
}
