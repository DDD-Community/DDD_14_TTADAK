import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { beforeEach, describe, expect, it } from 'vitest';

import { TraceStudyPage } from '@/pages/trace-study/TraceStudyPage';
import { markTutorialSeen } from '@/shared/lib/tutorialSeen';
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

  describe('단계 완료 화면의 회차 목록으로', () => {
    beforeEach(() => markTutorialSeen('trace'));

    // 한 문장짜리 판을 다 쓰고 완료 화면까지 간다.
    const finishBoard = async (materialId?: number) => {
      // feature 내부의 테스트 핸들러는 페이지에서 쓸 수 없어 서버 봉투를 직접 만든다.
      const envelope = (data: unknown) =>
        HttpResponse.json({ result: 'SUCCESS', data, error: null });
      server.use(
        http.post('*/sections/:sectionId/study-records', () =>
          envelope({
            studyRecordId: 7,
            activity: 'TYPING',
            sectionOrder: 1,
            sectionTitle: '선사 시대',
            lastOpenedSeq: 0,
            sentences: [{ sentenceId: 10, seq: 1, paragraphSeq: 1, text: '가', written: false }],
          }),
        ),
        http.put('*/study-records/:studyRecordId/cell-counts', () =>
          envelope({
            completed: false,
            writtenCharCount: null,
            progress: {
              progressPercent: 0,
              remainingSentenceCount: 0,
              accuracyPercent: null,
              resumeSeq: null,
            },
          }),
        ),
        http.patch('*/study-records/:studyRecordId', () => envelope(null)),
      );
      const rootRoute = createRootRoute();
      const router = createRouter({
        routeTree: rootRoute.addChildren([
          createRoute({
            getParentRoute: () => rootRoute,
            path: '/trace',
            component: () => <TraceStudyPage sectionId={3} materialId={materialId} />,
          }),
          createRoute({
            getParentRoute: () => rootRoute,
            path: '/materials/$materialId',
            component: () => <h1>회차 목록</h1>,
          }),
          createRoute({
            getParentRoute: () => rootRoute,
            path: '/',
            component: () => <h1>내 자료</h1>,
          }),
        ]),
        history: createMemoryHistory({ initialEntries: ['/trace'] }),
      });
      const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
      render(
        <QueryClientProvider client={queryClient}>
          <RouterProvider router={router} />
        </QueryClientProvider>,
      );
      const user = userEvent.setup();
      await screen.findByRole('heading', { name: /1회차/ });
      await user.keyboard('가');
      await user.click(screen.getByRole('button', { name: '완료하기' }));
      await user.click(await screen.findByRole('button', { name: '회차 목록으로' }));
      return router;
    };

    it('회차 목록에서 들어왔으면 그 자료의 회차 목록으로 간다', async () => {
      const router = await finishBoard(12);
      expect(await screen.findByRole('heading', { name: '회차 목록' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/materials/12');
    });

    it('자료를 모르면 내 자료로 간다', async () => {
      const router = await finishBoard();
      expect(await screen.findByRole('heading', { name: '내 자료' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/');
    });
  });
});
