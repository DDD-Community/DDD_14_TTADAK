import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { act, render, screen } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { POLL_INTERVAL_MS, SLOW_NOTICE_MS, SPLIT_TIMEOUT_MS } from '@/features/section-split';
import { SectionSplitPage } from '@/pages/section-split/SectionSplitPage';
import { getGetMaterialStatusMockHandler } from '@/shared/api/generated/material/material.msw';
import type { GetMaterialStatus200 } from '@/shared/api/generated/model';
import { server } from '@/test/server';

const SPLITTING: GetMaterialStatus200 = {
  status: 'SPLITTING',
  isSplitSucceeded: null,
  failureReason: null,
  failedFileName: null,
};
const DRAFT: GetMaterialStatus200 = { ...SPLITTING, status: 'DRAFT', isSplitSucceeded: true };
const SPLIT_FAILED: GetMaterialStatus200 = {
  ...SPLITTING,
  status: 'FAILED',
  isSplitSucceeded: false,
  failureReason: 'SPLIT_FAILED',
};

/** 부를 때마다 차례로 응답하고, 마지막 응답은 계속 준다. 부른 횟수를 센다. */
const respondInOrder = (...responses: GetMaterialStatus200[]) => {
  const calls = { count: 0 };
  server.use(
    getGetMaterialStatusMockHandler(() => {
      const response = responses[Math.min(calls.count, responses.length - 1)];
      calls.count += 1;
      return response;
    }),
  );
  return calls;
};

// 앱 라우터는 pages에서 import할 수 없어, 이 화면과 홈·404만 든 라우터로 띄운다.
const renderAt = (path: string) => {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  const rootRoute = createRootRoute({
    notFoundComponent: () => <h1>페이지를 찾을 수 없어요</h1>,
  });
  const homeRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/',
    component: () => <h1>홈</h1>,
  });
  const splitRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/materials/$materialId/split',
    params: {
      parse: ({ materialId }) => ({ materialId: Number(materialId) }),
      stringify: ({ materialId }) => ({ materialId: String(materialId) }),
    },
    component: SectionSplitPage,
  });
  const router = createRouter({
    routeTree: rootRoute.addChildren([homeRoute, splitRoute]),
    history: createMemoryHistory({ initialEntries: [path] }),
  });
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  );
  return router;
};

const advance = (ms: number) => act(() => vi.advanceTimersByTimeAsync(ms));

describe('SectionSplitPage', () => {
  beforeEach(() => {
    vi.useFakeTimers({ shouldAdvanceTime: true });
  });
  afterEach(() => {
    vi.useRealTimers();
  });

  it('나누는 중이면 3.1을 보여 주고 두 버튼은 누를 수 없다', async () => {
    respondInOrder(SPLITTING);
    renderAt('/materials/12/split');

    expect(
      await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
    ).toBeInTheDocument();
    expect(screen.getByRole('progressbar', { name: '회차 나누는 중...' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: '전체 다시 나누기' })).toBeDisabled();
    expect(screen.getByRole('button', { name: '이대로 시작하기' })).toBeDisabled();
  });

  it('2초마다 상태를 묻고, 초안이 되면 3.2로 바뀐 뒤 묻기를 멈춘다', async () => {
    const calls = respondInOrder(SPLITTING, SPLITTING, DRAFT);
    renderAt('/materials/12/split');
    await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' });

    await advance(POLL_INTERVAL_MS);
    await vi.waitFor(() => expect(calls.count).toBe(2));
    await advance(POLL_INTERVAL_MS);

    expect(
      await screen.findByRole('heading', { name: '회차를 확인하고 조정해 주세요' }),
    ).toBeInTheDocument();
    await advance(POLL_INTERVAL_MS * 3);
    expect(calls.count).toBe(3);
  });

  it('나누기에 실패하면 3.3으로 바뀐다', async () => {
    respondInOrder(SPLITTING, SPLIT_FAILED);
    renderAt('/materials/12/split');
    await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' });

    await advance(POLL_INTERVAL_MS);

    expect(
      await screen.findByRole('heading', { name: '회차를 나누지 못했어요' }),
    ).toBeInTheDocument();
  });

  it('폴링 중 한 번 실패해도 에러 화면으로 가지 않고 다음 주기에 다시 묻는다', async () => {
    let count = 0;
    server.use(
      http.get('*/materials/:materialId/status', () => {
        count += 1;
        if (count === 2) return HttpResponse.error();
        return HttpResponse.json({
          result: 'SUCCESS',
          data: count >= 3 ? DRAFT : SPLITTING,
          error: null,
        });
      }),
    );
    renderAt('/materials/12/split');
    await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' });

    await advance(POLL_INTERVAL_MS);
    await vi.waitFor(() => expect(count).toBe(2));
    expect(
      screen.getByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
    ).toBeInTheDocument();
    await advance(POLL_INTERVAL_MS);

    expect(
      await screen.findByRole('heading', { name: '회차를 확인하고 조정해 주세요' }),
    ).toBeInTheDocument();
  });

  it('10초가 지나면 걸리는 시간을 알리고, 2분이 넘으면 3.3으로 바꾼다', async () => {
    respondInOrder(SPLITTING);
    renderAt('/materials/12/split');
    await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' });
    expect(screen.queryByText('보통 1~2분 걸려요')).not.toBeInTheDocument();

    await advance(SLOW_NOTICE_MS);
    expect(screen.getByText('보통 1~2분 걸려요')).toBeInTheDocument();

    await advance(SPLIT_TIMEOUT_MS - SLOW_NOTICE_MS);
    expect(
      await screen.findByRole('heading', { name: '회차를 나누지 못했어요' }),
    ).toBeInTheDocument();
  });

  it('2분이 넘어 3.3을 보이는 동안에도 묻고, 서버가 늦게 끝내면 3.2로 간다', async () => {
    let done = false;
    server.use(getGetMaterialStatusMockHandler(() => (done ? DRAFT : SPLITTING)));
    renderAt('/materials/12/split');
    await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' });
    await advance(SPLIT_TIMEOUT_MS);
    expect(
      await screen.findByRole('heading', { name: '회차를 나누지 못했어요' }),
    ).toBeInTheDocument();

    done = true;
    await advance(POLL_INTERVAL_MS);

    expect(
      await screen.findByRole('heading', { name: '회차를 확인하고 조정해 주세요' }),
    ).toBeInTheDocument();
  });

  it('확정한 자료면 홈으로 보낸다', async () => {
    respondInOrder({ ...DRAFT, status: 'CONFIRMED' });
    const router = renderAt('/materials/12/split');

    await vi.waitFor(() => expect(router.state.location.pathname).toBe('/'));
  });

  it('없거나 다른 회원의 자료면 404 화면을 보여 준다', async () => {
    server.use(
      http.get('*/materials/:materialId/status', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { status: 404, code: 'DEFAULT_NOT_FOUND', message: '없음' },
          },
          { status: 404 },
        ),
      ),
    );
    renderAt('/materials/99/split');

    expect(
      await screen.findByRole('heading', { name: '페이지를 찾을 수 없어요' }),
    ).toBeInTheDocument();
  });
});
