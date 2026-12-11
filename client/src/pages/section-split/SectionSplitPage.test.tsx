import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { act, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { POLL_INTERVAL_MS, SLOW_NOTICE_MS, SPLIT_TIMEOUT_MS } from '@/features/section-split';
import { SectionSplitPage } from '@/pages/section-split/SectionSplitPage';
import { getGetMaterialStatusMockHandler } from '@/shared/api/generated/material/material.msw';
import type { GetDraft200, GetMaterialStatus200 } from '@/shared/api/generated/model';
import {
  getConfirmMaterialMockHandler,
  getCreateSplitMockHandler,
  getGetDraftMockHandler,
} from '@/shared/api/generated/section/section.msw';
import { useToastStore } from '@/shared/ui/toast-store';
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

const DRAFT_DATA: GetDraft200 = {
  materialTitle: '한국사 요약',
  sectionCount: 2,
  charCount: 2420,
  estimatedMinutes: 24,
  sections: [
    {
      sectionOrder: 1,
      title: '선사 시대부터 고조선',
      keywords: ['빗살무늬토기', '고인돌', '8조법'],
      charCount: 1180,
      estimatedMinutes: 12,
      content: '구석기 시대 사람들은 뗀석기를 쓰며...',
    },
    {
      sectionOrder: 2,
      title: '삼국 시대부터 남북국 시대까지',
      keywords: ['광개토대왕'],
      charCount: 1240,
      estimatedMinutes: 12,
      content: '고구려는 광개토대왕 때...',
    },
  ],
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
    server.use(getGetDraftMockHandler(DRAFT_DATA));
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

  it('초안이면 초안을 불러와 회차 카드를 보여 준다', async () => {
    respondInOrder(DRAFT);
    renderAt('/materials/12/split');

    const list = await screen.findByRole('list', { name: '회차 목록' });
    expect(
      screen.getByRole('heading', { level: 1, name: '회차를 확인하고 조정해 주세요' }),
    ).toBeInTheDocument();
    expect(screen.getByText('2,420자')).toBeInTheDocument();
    expect(screen.getByText('약 24분')).toBeInTheDocument();
    expect(
      within(list)
        .getAllByRole('heading', { level: 2 })
        .map((h) => h.textContent),
    ).toEqual(['선사 시대부터 고조선', '삼국 시대부터 남북국 시대까지']);
  });

  it('초안을 부르는 사이에 상태가 바뀌면(409) 상태를 다시 묻는다', async () => {
    const calls = respondInOrder(DRAFT, SPLITTING);
    server.use(
      http.get('*/materials/:materialId/draft', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { status: 409, code: 'MATERIAL_DRAFT_NOT_READY', message: '초안 없음' },
          },
          { status: 409 },
        ),
      ),
    );
    renderAt('/materials/12/split');

    await vi.waitFor(() => expect(calls.count).toBe(2));
    expect(
      await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
    ).toBeInTheDocument();
  });

  describe('회차 확정', () => {
    const errorResponse = (status: number, code: string) =>
      http.post('*/materials/:materialId/confirmation', () =>
        HttpResponse.json(
          { result: 'ERROR', data: null, error: { status, code, message: '실패' } },
          { status },
        ),
      );

    afterEach(() => {
      useToastStore.setState({ toasts: [] });
    });

    // 처음에는 3.1의 꺼진 같은 이름 버튼이 있어, 회차 목록이 뜬 뒤의 버튼을 찾는다.
    const findConfirmButton = async () => {
      await screen.findByRole('list', { name: '회차 목록' });
      return screen.getByRole('button', { name: '이대로 시작하기' });
    };

    it('[이대로 시작하기]를 누르면 초안 그대로 확정하고 홈으로 간다', async () => {
      respondInOrder(DRAFT);
      const bodies: unknown[] = [];
      server.use(
        getConfirmMaterialMockHandler(async ({ request }) => {
          bodies.push(await request.json());
          return { materialId: 12, status: 'CONFIRMED', sectionCount: 2 };
        }),
      );
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      const router = renderAt('/materials/12/split');

      await user.click(await findConfirmButton());

      await vi.waitFor(() => expect(router.state.location.pathname).toBe('/'));
      expect(bodies).toEqual([
        {
          sections: [
            {
              title: '선사 시대부터 고조선',
              keywords: ['빗살무늬토기', '고인돌', '8조법'],
              content: '구석기 시대 사람들은 뗀석기를 쓰며...',
            },
            {
              title: '삼국 시대부터 남북국 시대까지',
              keywords: ['광개토대왕'],
              content: '고구려는 광개토대왕 때...',
            },
          ],
        },
      ]);
    });

    it('확정하는 동안 버튼은 로딩이고 다시 눌러도 한 번만 보낸다', async () => {
      respondInOrder(DRAFT);
      let count = 0;
      let release = () => {};
      server.use(
        getConfirmMaterialMockHandler(async () => {
          count += 1;
          await new Promise<void>((resolve) => {
            release = resolve;
          });
          return { materialId: 12, status: 'CONFIRMED', sectionCount: 2 };
        }),
      );
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      renderAt('/materials/12/split');
      const button = await findConfirmButton();

      await user.click(button);
      await vi.waitFor(() => expect(button).toHaveAttribute('aria-busy', 'true'));
      await user.click(button);
      await user.click(button);

      expect(count).toBe(1);
      release();
    });

    it('문장을 만들지 못하면(500) 화면에 남아 다시 확정하라고 알린다', async () => {
      respondInOrder(DRAFT);
      server.use(errorResponse(500, 'DEFAULT_INTERNAL_ERROR'));
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      renderAt('/materials/12/split');
      const button = await findConfirmButton();

      await user.click(button);

      await vi.waitFor(() =>
        expect(useToastStore.getState().toasts.map((t) => t.message)).toEqual([
          '필사를 준비하지 못했어요. 잠시 뒤 다시 확정해 주세요.',
        ]),
      );
      expect(button).toBeEnabled();
      expect(button).not.toHaveAttribute('aria-busy');
    });

    it('이미 초안이 아니면(409) 상태를 다시 물어 맞는 화면으로 간다', async () => {
      const calls = respondInOrder(DRAFT, { ...DRAFT, status: 'CONFIRMED' });
      server.use(errorResponse(409, 'MATERIAL_NOT_DRAFT'));
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      const router = renderAt('/materials/12/split');

      await user.click(await findConfirmButton());

      await vi.waitFor(() => expect(router.state.location.pathname).toBe('/'));
      expect(calls.count).toBe(2);
      expect(useToastStore.getState().toasts).toEqual([]);
    });
  });

  describe('회차 나누기 실패', () => {
    afterEach(() => {
      useToastStore.setState({ toasts: [] });
    });

    /** 다시 나누기 요청의 방식을 모은다. */
    const captureSplits = () => {
      const methods: unknown[] = [];
      server.use(
        getCreateSplitMockHandler(async ({ request }) => {
          methods.push(((await request.json()) as { splitMethod: string }).splitMethod);
          return { materialId: 12, status: 'SPLITTING' };
        }),
      );
      return methods;
    };

    it('실패 안내와 [나누지 않고 시작] [다시 나누기] [내 자료로 돌아가기]를 보인다', async () => {
      respondInOrder(SPLIT_FAILED);
      renderAt('/materials/12/split');

      expect(
        await screen.findByRole('heading', { name: '회차를 나누지 못했어요' }),
      ).toBeInTheDocument();
      expect(
        screen.getByText('원문은 그대로 있어요. 다시 나누거나, 나누지 않고 시작할 수 있어요.'),
      ).toBeInTheDocument();
      expect(screen.getByText('이럴 때 자주 생겨요')).toBeInTheDocument();
      expect(screen.getByRole('button', { name: '나누지 않고 시작' })).toBeEnabled();
      expect(screen.getByRole('button', { name: '다시 나누기' })).toBeEnabled();
      expect(screen.getByRole('link', { name: '내 자료로 돌아가기' })).toHaveAttribute('href', '/');
    });

    it('[다시 나누기]는 AI로 다시 나누고 3.1로 돌아간다', async () => {
      respondInOrder(SPLIT_FAILED, SPLITTING);
      const methods = captureSplits();
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      renderAt('/materials/12/split');

      await user.click(await screen.findByRole('button', { name: '다시 나누기' }));

      expect(
        await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
      ).toBeInTheDocument();
      expect(methods).toEqual(['AUTO']);
    });

    it('[나누지 않고 시작]은 나누지 않고 1회차로 만들고, 정리하는 동안 3.1을 보인다', async () => {
      respondInOrder(SPLIT_FAILED, { ...SPLITTING, status: 'REFINING' });
      const methods = captureSplits();
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      renderAt('/materials/12/split');

      await user.click(await screen.findByRole('button', { name: '나누지 않고 시작' }));

      expect(
        await screen.findByRole('progressbar', { name: '원문 정리하는 중...' }),
      ).toBeInTheDocument();
      expect(methods).toEqual(['NONE']);
    });

    it('[내 자료로 돌아가기]는 홈으로 간다', async () => {
      respondInOrder(SPLIT_FAILED);
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      const router = renderAt('/materials/12/split');

      await user.click(await screen.findByRole('link', { name: '내 자료로 돌아가기' }));

      await vi.waitFor(() => expect(router.state.location.pathname).toBe('/'));
    });

    it('2분이 넘은 뒤 서버가 아직 나누는 중이면(409) 3.1로 돌아가 다시 기다린다', async () => {
      respondInOrder(SPLITTING);
      server.use(
        http.post('*/materials/:materialId/splits', () =>
          HttpResponse.json(
            {
              result: 'ERROR',
              data: null,
              error: { status: 409, code: 'MATERIAL_NOT_SPLITTABLE', message: '나눌 수 없음' },
            },
            { status: 409 },
          ),
        ),
      );
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      renderAt('/materials/12/split');
      await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' });
      await advance(SPLIT_TIMEOUT_MS);

      await user.click(await screen.findByRole('button', { name: '다시 나누기' }));

      expect(
        await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
      ).toBeInTheDocument();
      expect(useToastStore.getState().toasts).toEqual([]);
    });

    it('다시 나누기 요청이 실패하면 화면에 남아 알린다', async () => {
      respondInOrder(SPLIT_FAILED);
      server.use(http.post('*/materials/:materialId/splits', () => HttpResponse.error()));
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
      renderAt('/materials/12/split');

      await user.click(await screen.findByRole('button', { name: '다시 나누기' }));

      await vi.waitFor(() =>
        expect(useToastStore.getState().toasts.map((t) => t.message)).toEqual([
          '다시 나누지 못했어요. 잠시 뒤 다시 시도해 주세요.',
        ]),
      );
      expect(screen.getByRole('heading', { name: '회차를 나누지 못했어요' })).toBeInTheDocument();
    });

    it('글 뽑기에 실패한 자료는 3.3이 아니라 다시 올리라는 안내를 보인다', async () => {
      respondInOrder({ ...SPLIT_FAILED, failureReason: 'SCANNED_PDF' });
      renderAt('/materials/12/split');

      expect(
        await screen.findByRole('heading', { name: '스캔한 PDF는 아직 올릴 수 없어요' }),
      ).toBeInTheDocument();
      expect(screen.getByText('글자로 된 PDF를 올려 주세요.')).toBeInTheDocument();
      expect(screen.queryByRole('button', { name: '다시 나누기' })).not.toBeInTheDocument();
      expect(screen.getByRole('link', { name: '내 자료로 돌아가기' })).toHaveAttribute('href', '/');
    });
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
