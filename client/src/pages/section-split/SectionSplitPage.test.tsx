import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { act, render, screen, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { SectionSplitPage } from '@/pages/section-split/SectionSplitPage';
import type { MaterialStatus } from '@/shared/api/generated/model/materialStatus';
import { server } from '@/test/server';

const statusBody = (status: MaterialStatus) => ({
  result: 'SUCCESS',
  data: {
    status,
    isSplitSucceeded: status === 'DRAFT' ? true : status === 'FAILED' ? false : null,
    failureReason: status === 'FAILED' ? 'SPLIT_FAILED' : null,
    failedFileName: null,
  },
  error: null,
});

/** 부를 때마다 statuses를 차례로 답한다. 끝나면 마지막 값을 되풀이한다. */
const answerStatuses = (...statuses: MaterialStatus[]) => {
  const calls = { count: 0 };
  server.use(
    http.get('*/materials/:materialId/status', () => {
      const status = statuses[Math.min(calls.count, statuses.length - 1)] ?? 'SPLITTING';
      calls.count += 1;
      return HttpResponse.json(statusBody(status));
    }),
  );
  return calls;
};

const renderSplitPage = async () => {
  const rootRoute = createRootRoute();
  const splitRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/materials/$materialId/split',
    component: () => <SectionSplitPage materialId={12} />,
  });
  const router = createRouter({
    routeTree: rootRoute.addChildren([splitRoute]),
    history: createMemoryHistory({ initialEntries: ['/materials/12/split'] }),
  });
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  );
  await screen.findByRole('heading', { level: 1 });
};

const advance = async (ms: number) => {
  await act(async () => {
    await vi.advanceTimersByTimeAsync(ms);
  });
};

describe('SectionSplitPage', () => {
  beforeEach(() => vi.useFakeTimers({ shouldAdvanceTime: true }));
  afterEach(() => vi.useRealTimers());

  it('나누는 동안 진행 문구와 자리 카드를 보여 주고 버튼을 누를 수 없다', async () => {
    answerStatuses('SPLITTING');
    await renderSplitPage();

    expect(
      await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
    ).toBeVisible();
    expect(await screen.findByText('회차 나누는 중...')).toBeVisible();
    expect(screen.getByRole('button', { name: '전체 다시 나누기' })).toBeDisabled();
    expect(screen.getByRole('button', { name: '이대로 시작하기' })).toBeDisabled();
    const slots = within(screen.getByRole('list', { name: '나눌 회차 자리' })).getAllByRole(
      'listitem',
    );
    expect(slots).toHaveLength(3);
    expect(slots[0]).toHaveTextContent('1회차범위를 찾는 중…');
    // Figma 3.x 헤더처럼 학습 단계 탭을 보인다.
    expect(
      within(screen.getByRole('list', { name: '학습 단계' })).getAllByRole('listitem'),
    ).toHaveLength(3);
  });

  it('글을 뽑는 중이면 문서 읽는 중을 보여 준다', async () => {
    answerStatuses('EXTRACTING');
    await renderSplitPage();

    expect(await screen.findByText('문서 읽는 중...')).toBeVisible();
  });

  it('2초마다 다시 묻다가 초안이 나오면 회차 확인으로 바꾸고 더 묻지 않는다', async () => {
    const calls = answerStatuses('EXTRACTING', 'SPLITTING', 'DRAFT');
    await renderSplitPage();
    await screen.findByText('문서 읽는 중...');

    await advance(2000);
    expect(await screen.findByText('회차 나누는 중...')).toBeVisible();
    await advance(2000);

    expect(await screen.findByRole('heading', { name: '회차를 나눴어요' })).toBeVisible();
    await advance(6000);
    expect(calls.count).toBe(3);
  });

  it('실패하면 나누기 실패로 바꾼다', async () => {
    answerStatuses('SPLITTING', 'FAILED');
    await renderSplitPage();

    await advance(2000);

    expect(await screen.findByRole('heading', { name: '회차를 나누지 못했어요' })).toBeVisible();
  });

  it('2분이 넘으면 나누기 실패로 바꾼다', async () => {
    answerStatuses('SPLITTING');
    await renderSplitPage();
    await screen.findByText('회차 나누는 중...');

    await advance(119_000);
    expect(screen.getByRole('heading', { name: '자료를 회차로 나누는 중이에요' })).toBeVisible();

    await advance(1000);
    expect(screen.getByRole('heading', { name: '회차를 나누지 못했어요' })).toBeVisible();
  });

  it('처리 상태를 못 불러오면 다시 시도하게 한다', async () => {
    server.use(
      http.get('*/materials/:materialId/status', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { status: 404, code: 'DEFAULT_NOT_FOUND', message: 'x', data: null },
          },
          { status: 404 },
        ),
      ),
    );
    await renderSplitPage();

    expect(
      await screen.findByRole('heading', { name: '처리 상태를 불러오지 못했어요' }),
    ).toBeVisible();
    expect(screen.getByRole('button', { name: '다시 시도' })).toBeEnabled();
  });
});
