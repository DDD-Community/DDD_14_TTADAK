import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  createMemoryHistory,
  createRootRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { render, screen, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { describe, expect, it } from 'vitest';

import { TraceStudyPage } from '@/pages/trace-study/TraceStudyPage';
import { server } from '@/test/server';

const renderPage = () => {
  const rootRoute = createRootRoute({ component: () => <TraceStudyPage sectionId={3} /> });
  const router = createRouter({
    routeTree: rootRoute,
    history: createMemoryHistory({ initialEntries: ['/'] }),
  });
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  );
};

describe('TraceStudyPage', () => {
  it('헤더에 지금 학습 단계를 표시한다', async () => {
    server.use(http.post('*/sections/:sectionId/study-records', () => new Promise(() => {})));
    renderPage();

    const steps = await screen.findByRole('list', { name: '학습 단계' });
    expect(within(steps).getByText('따라쓰기')).toHaveAttribute('aria-current', 'step');
    expect(within(steps).getByText('빈칸')).not.toHaveAttribute('aria-current');
  });

  it('판을 열지 못하면 다시 시도할 수 있다', async () => {
    server.use(
      http.post('*/sections/:sectionId/study-records', () =>
        HttpResponse.json(
          { result: 'ERROR', data: null, error: { code: 'INTERNAL', message: '오류' } },
          { status: 500 },
        ),
      ),
    );
    renderPage();

    expect(await screen.findByText('따라 쓰기를 열지 못했어요')).toBeVisible();
    expect(screen.getByRole('button', { name: '다시 시도' })).toBeEnabled();
  });
});
