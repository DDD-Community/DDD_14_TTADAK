import { focusManager, QueryClient, QueryClientProvider } from '@tanstack/react-query';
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

import { SectionSplitPage } from '@/pages/section-split/SectionSplitPage';
import type { GetDraft200 } from '@/shared/api/generated/model/getDraft200';
import type { MaterialStatus } from '@/shared/api/generated/model/materialStatus';
import { getGetDraftMockHandler } from '@/shared/api/generated/section/section.msw';
import { DialogHost, Toaster } from '@/shared/ui';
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

const section = (sectionOrder: number, title: string, content: string, keywords: string[]) => ({
  sectionOrder,
  title,
  keywords,
  charCount: content.length,
  // 6,000자 미만은 서버도 글자 수 ÷ 100을 반올림한다.
  estimatedMinutes: Math.max(Math.round(content.length / 100), 1),
  content,
});

const draftOf = (...sections: ReturnType<typeof section>[]): NonNullable<GetDraft200> => ({
  materialTitle: '한국사 핵심정리',
  sectionCount: sections.length,
  charCount: sections.reduce((sum, item) => sum + (item.charCount ?? 0), 0),
  estimatedMinutes: 1,
  sections,
});

const renderSplitPage = async () => {
  const rootRoute = createRootRoute();
  const splitRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/materials/$materialId/split',
    component: () => <SectionSplitPage materialId={12} />,
  });
  const homeRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/',
    component: () => <h1>내 자료</h1>,
  });
  const sectionListRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/materials/$materialId',
    component: () => <h1>회차 목록</h1>,
  });
  // 글 뽑기에 실패하면 돌아가는 자료 넣기 자리. 넘어간 경로와 state만 확인한다.
  const uploadRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/upload',
    component: () => <h1>자료 넣기</h1>,
  });
  const router = createRouter({
    routeTree: rootRoute.addChildren([homeRoute, uploadRoute, splitRoute, sectionListRoute]),
    history: createMemoryHistory({ initialEntries: ['/materials/12/split'] }),
  });
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
      <Toaster />
      <DialogHost />
    </QueryClientProvider>,
  );
  await screen.findByRole('heading', { level: 1 });
  return { router };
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
    server.use(
      getGetDraftMockHandler(
        draftOf(
          section(1, '고려시대', '가'.repeat(900), []),
          section(2, '조선시대', '나'.repeat(900), []),
        ),
      ),
    );
    await renderSplitPage();
    await screen.findByText('문서 읽는 중...');

    await advance(2000);
    expect(await screen.findByText('회차 나누는 중...')).toBeVisible();
    await advance(2000);

    expect(
      await screen.findByRole('heading', { name: '회차를 확인하고 조정해 주세요' }),
    ).toBeVisible();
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

  describe('회차 확인', () => {
    it('초안의 회차를 순서대로 카드로 보여 주고 합계를 보여 준다', async () => {
      answerStatuses('DRAFT');
      server.use(
        getGetDraftMockHandler(
          draftOf(
            section(2, '고려시대', '가'.repeat(1240), ['왕건', '광종']),
            section(1, '선사 시대부터 남북국 시대까지', '나'.repeat(912), ['고인돌']),
            section(3, '', '다'.repeat(1642), []),
          ),
        ),
      );
      await renderSplitPage();

      const list = await screen.findByRole('list', { name: '회차 목록' });
      const cards = within(list).getAllByRole('article');
      expect(cards.map((card) => card.getAttribute('aria-label'))).toEqual([
        '1회차 선사 시대부터 남북국 시대까지',
        '2회차 고려시대',
        '3회차 3회차',
      ]);
      expect(within(cards[1]).getByText('1,240자')).toBeVisible();
      expect(within(cards[1]).getByText('#왕건 #광종')).toBeVisible();
      expect(within(cards[1]).getByText('약 12분')).toBeVisible();
      expect(within(cards[2]).queryByText(/#/)).not.toBeInTheDocument();

      const summary = screen.getByText('전체 회차').parentElement!.parentElement!;
      expect(within(summary).getByText('3회차')).toBeVisible();
      expect(within(summary).getByText('3,794자')).toBeVisible();
      expect(within(summary).getByText('약 38분')).toBeVisible();
    });

    it('회차 확인 중에 처리 상태를 다시 묻다 실패해도 목록을 그대로 둔다', async () => {
      answerStatuses('DRAFT');
      server.use(getGetDraftMockHandler(draftOf(section(1, '고려시대', '가'.repeat(400), []))));
      await renderSplitPage();
      await screen.findByRole('list', { name: '회차 목록' });

      const failed = { count: 0 };
      server.use(
        http.get('*/materials/:materialId/status', () => {
          failed.count += 1;
          return HttpResponse.json({ result: 'ERROR' }, { status: 500 });
        }),
      );
      act(() => {
        focusManager.setFocused(false);
        focusManager.setFocused(true);
      });
      await vi.waitFor(() => expect(failed.count).toBe(1));
      await act(() => vi.advanceTimersByTimeAsync(50));

      expect(screen.queryByRole('heading', { name: '처리 상태를 불러오지 못했어요' })).toBeNull();
      expect(screen.getByRole('list', { name: '회차 목록' })).toBeVisible();
      focusManager.setFocused(undefined);
    });

    it('회차가 하나면 자료가 짧아 1회차로 만들었다고 알린다', async () => {
      answerStatuses('DRAFT');
      server.use(getGetDraftMockHandler(draftOf(section(1, '고려시대', '가'.repeat(400), []))));
      await renderSplitPage();

      expect(
        await screen.findByRole('heading', { name: '자료가 짧아 1회차로 만들었어요' }),
      ).toBeVisible();
      expect(screen.getAllByRole('article')).toHaveLength(1);
    });

    it('초안을 못 불러오면 다시 시도하게 한다', async () => {
      answerStatuses('DRAFT');
      server.use(
        http.get('*/materials/:materialId/draft', () =>
          HttpResponse.json(
            {
              result: 'ERROR',
              data: null,
              error: { status: 500, code: 'DEFAULT_INTERNAL_ERROR', message: 'x', data: null },
            },
            { status: 500 },
          ),
        ),
      );
      await renderSplitPage();

      expect(
        await screen.findByRole('heading', { name: '회차를 불러오지 못했어요' }),
      ).toBeVisible();
      expect(screen.getByRole('button', { name: '다시 시도' })).toBeEnabled();
    });
  });

  describe('회차 확정', () => {
    const errorBody = (status: number, code: string, data: unknown = null) => ({
      result: 'ERROR',
      data: null,
      error: { status, code, message: 'x', data },
    });

    /** 처음에는 나누는 중 화면에도 같은 이름의 버튼이 있어, 회차 목록이 나온 뒤에 찾는다. */
    const findConfirmButton = async () => {
      await screen.findByRole('list', { name: '회차 목록' });
      return screen.getByRole('button', { name: '이대로 시작하기' });
    };

    const showDraft = () => {
      answerStatuses('DRAFT');
      server.use(
        getGetDraftMockHandler(
          draftOf(
            section(1, '고려시대', '가'.repeat(900), ['왕건']),
            section(2, '', '나'.repeat(800), ['세종']),
          ),
        ),
      );
    };

    it('이대로 시작하기를 누르면 화면 순서대로 확정하고 회차 목록으로 간다', async () => {
      showDraft();
      const bodies: unknown[] = [];
      server.use(
        http.post('*/materials/:materialId/confirmation', async ({ request }) => {
          bodies.push(await request.json());
          return HttpResponse.json({ result: 'SUCCESS', data: null, error: null });
        }),
      );
      const { router } = await renderSplitPage();
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime.bind(vi) });

      await user.click(await findConfirmButton());

      expect(await screen.findByRole('heading', { name: '회차 목록' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/materials/12');
      expect(screen.getByText('회차를 확정했어요')).toBeVisible();
      // 뒤로 가도 확정한 회차 나누기 화면으로 돌아오지 않는다.
      expect(router.history.length).toBe(1);
      expect(bodies).toEqual([
        {
          sections: [
            { title: '고려시대', keywords: ['왕건'], content: '가'.repeat(900) },
            { title: '2회차', keywords: ['세종'], content: '나'.repeat(800) },
          ],
        },
      ]);
    });

    it('확정하는 동안 버튼에 스피너를 보이고 두 번 눌러도 한 번만 보낸다', async () => {
      showDraft();
      const calls = { count: 0 };
      let answer = () => {};
      server.use(
        http.post('*/materials/:materialId/confirmation', async () => {
          calls.count += 1;
          await new Promise<void>((resolve) => {
            answer = resolve;
          });
          return HttpResponse.json({ result: 'SUCCESS', data: null, error: null });
        }),
      );
      await renderSplitPage();
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime.bind(vi) });
      const button = await findConfirmButton();

      await user.click(button);
      await user.click(button);

      expect(button).toHaveAttribute('aria-busy', 'true');
      expect(screen.getByRole('button', { name: '전체 다시 나누기' })).toBeDisabled();
      expect(calls.count).toBe(1);
      answer();
      expect(await screen.findByRole('heading', { name: '회차 목록' })).toBeVisible();
    });

    it('확정이 거절되면 걸린 회차를 알리고 화면에 남는다', async () => {
      showDraft();
      server.use(
        http.post('*/materials/:materialId/confirmation', () =>
          HttpResponse.json(
            errorBody(400, 'DEFAULT_VALIDATION_FAILED', [
              { field: 'sections[1].content', reason: 'x' },
            ]),
            { status: 400 },
          ),
        ),
      );
      await renderSplitPage();
      const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime.bind(vi) });

      await user.click(await findConfirmButton());

      expect(
        await screen.findByText('2회차를 확정할 수 없어요. 제목과 내용을 확인해 주세요.'),
      ).toBeVisible();
      expect(screen.getByRole('heading', { name: '회차를 확인하고 조정해 주세요' })).toBeVisible();
      expect(screen.getByRole('button', { name: '이대로 시작하기' })).toBeEnabled();
    });

    it('이미 확정한 자료면 회차 확인 대신 회차 목록으로 보낸다', async () => {
      answerStatuses('CONFIRMED');
      server.use(
        http.get('*/materials/:materialId/draft', () =>
          HttpResponse.json({ result: 'SUCCESS', data: null, error: null }),
        ),
      );
      const { router } = await renderSplitPage();

      expect(await screen.findByRole('heading', { name: '회차 목록' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/materials/12');
    });
  });

  describe('나누기 실패', () => {
    const answerSplits = () => {
      const methods: unknown[] = [];
      server.use(
        http.post('*/materials/:materialId/splits', async ({ request }) => {
          methods.push(await request.json());
          return HttpResponse.json(
            { result: 'SUCCESS', data: { materialId: 12, status: 'SPLITTING' }, error: null },
            { status: 202 },
          );
        }),
      );
      return methods;
    };

    const setup = () => userEvent.setup({ advanceTimers: vi.advanceTimersByTime.bind(vi) });

    it('실패 화면의 문구와 이럴 때 생기는 까닭을 보여 준다', async () => {
      answerStatuses('FAILED');
      await renderSplitPage();

      expect(await screen.findByRole('heading', { name: '회차를 나누지 못했어요' })).toBeVisible();
      expect(
        screen.getByText('원문은 그대로 있어요. 다시 나누거나, 나누지 않고 시작할 수 있어요.'),
      ).toBeVisible();
      expect(screen.getByText('이럴 때 자주 생겨요')).toBeVisible();
      expect(screen.getByRole('link', { name: '내 자료로 돌아가기' })).toHaveAttribute(
        'href',
        '/home',
      );
    });

    it('다시 나누기는 AI로 다시 나누고 나누는 중 화면으로 돌아간다', async () => {
      answerStatuses('FAILED', 'SPLITTING');
      const methods = answerSplits();
      await renderSplitPage();
      const user = setup();

      await user.click(await screen.findByRole('button', { name: '다시 나누기' }));

      expect(
        await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
      ).toBeVisible();
      expect(methods).toEqual([{ splitMethod: 'AUTO' }]);
    });

    it('나누지 않고 시작은 자료 전체를 1회차로 만들도록 보낸다', async () => {
      answerStatuses('FAILED', 'SPLITTING');
      const methods = answerSplits();
      await renderSplitPage();
      const user = setup();

      await user.click(await screen.findByRole('button', { name: '나누지 않고 시작' }));

      expect(
        await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
      ).toBeVisible();
      expect(methods).toEqual([{ splitMethod: 'NONE' }]);
    });

    it('2분을 넘겨 실패를 보였는데 서버가 아직 나누는 중이면 다시 요청하지 않고 다시 기다린다', async () => {
      answerStatuses('SPLITTING');
      const methods = answerSplits();
      await renderSplitPage();
      await screen.findByText('회차 나누는 중...');
      await advance(120_000);
      const user = setup();

      await user.click(screen.getByRole('button', { name: '다시 나누기' }));

      expect(screen.getByRole('heading', { name: '자료를 회차로 나누는 중이에요' })).toBeVisible();
      expect(methods).toEqual([]);
      await advance(119_000);
      expect(screen.getByRole('heading', { name: '자료를 회차로 나누는 중이에요' })).toBeVisible();
    });

    it.each([
      ['SCANNED_PDF', 'scanned.pdf'],
      ['ENCRYPTED_PDF', 'locked.pdf'],
      ['EXTRACTION_FAILED', 'broken.pdf'],
      ['TOO_SHORT', null],
    ] as const)(
      '글 뽑기 실패(%s)면 다시 나누기 없이 자료 넣기로 돌아가 이유를 넘긴다',
      async (reason, failedFileName) => {
        server.use(
          http.get('*/materials/:materialId/status', () =>
            HttpResponse.json({
              result: 'SUCCESS',
              data: {
                status: 'FAILED',
                isSplitSucceeded: false,
                failureReason: reason,
                failedFileName,
              },
              error: null,
            }),
          ),
        );
        const methods = answerSplits();
        const { router } = await renderSplitPage();

        expect(await screen.findByRole('heading', { name: '자료 넣기' })).toBeVisible();
        expect(router.state.location.pathname).toBe('/upload');
        expect(router.state.location.state.uploadFailure).toEqual({ reason, pasted: false });
        expect(screen.queryByRole('button', { name: '다시 나누기' })).not.toBeInTheDocument();
        expect(methods).toEqual([]);
      },
    );

    it('다시 나누기가 거절되면 알리고 실패 화면에 남는다', async () => {
      answerStatuses('FAILED');
      server.use(
        http.post('*/materials/:materialId/splits', () =>
          HttpResponse.json(
            {
              result: 'ERROR',
              data: null,
              error: { status: 409, code: 'MATERIAL_NOT_SPLITTABLE', message: 'x', data: null },
            },
            { status: 409 },
          ),
        ),
      );
      await renderSplitPage();
      const user = setup();

      await user.click(await screen.findByRole('button', { name: '다시 나누기' }));

      expect(
        await screen.findByText('아직 나누고 있어요. 잠시 뒤 다시 시도해 주세요.'),
      ).toBeVisible();
      expect(screen.getByRole('heading', { name: '회차를 나누지 못했어요' })).toBeVisible();
    });
  });

  describe('전체 다시 나누기', () => {
    const setup = () => userEvent.setup({ advanceTimers: vi.advanceTimersByTime.bind(vi) });

    /** 차례로 초안을 답한다. 끝나면 마지막 초안을 되풀이한다. */
    const answerDrafts = (...drafts: NonNullable<GetDraft200>[]) => {
      const calls = { count: 0 };
      server.use(
        getGetDraftMockHandler(() => {
          const draft = drafts[Math.min(calls.count, drafts.length - 1)];
          calls.count += 1;
          return draft;
        }),
      );
    };

    const firstDraft = draftOf(
      section(1, '고려시대', '가'.repeat(900), ['왕건']),
      section(2, '조선시대', '나'.repeat(900), ['세종']),
    );

    const answerSplits = () => {
      const methods: unknown[] = [];
      server.use(
        http.post('*/materials/:materialId/splits', async ({ request }) => {
          methods.push(await request.json());
          return HttpResponse.json(
            { result: 'SUCCESS', data: { materialId: 12, status: 'SPLITTING' }, error: null },
            { status: 202 },
          );
        }),
      );
      return methods;
    };

    const openRegenerate = async (user: ReturnType<typeof setup>) => {
      await screen.findByRole('list', { name: '회차 목록' });
      await user.click(screen.getByRole('button', { name: '전체 다시 나누기' }));
      return screen.findByRole('dialog', { name: '회차를 처음부터 다시 나눌까요?' });
    };

    it('먼저 묻고, 취소하면 그대로 둔다', async () => {
      answerStatuses('DRAFT');
      answerDrafts(firstDraft);
      const methods = answerSplits();
      await renderSplitPage();
      const user = setup();

      const confirmDialog = await openRegenerate(user);
      expect(confirmDialog).toHaveTextContent('바꾼 순서와 수정한 제목이 모두 사라져요.');
      await user.click(within(confirmDialog).getByRole('button', { name: '취소' }));

      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
      expect(methods).toEqual([]);
      expect(screen.getAllByRole('article')).toHaveLength(2);
    });

    it('확인하면 AI로 다시 나누고, 나누는 중을 지나 새 회차를 보여 준다', async () => {
      answerStatuses('DRAFT', 'SPLITTING', 'DRAFT');
      answerDrafts(
        firstDraft,
        draftOf(
          section(1, '선사', '다'.repeat(700), ['고인돌']),
          section(2, '고려', '라'.repeat(700), ['왕건']),
          section(3, '조선', '마'.repeat(700), ['세종']),
        ),
      );
      const methods = answerSplits();
      await renderSplitPage();
      const user = setup();

      const confirmDialog = await openRegenerate(user);
      await user.click(within(confirmDialog).getByRole('button', { name: '전체 다시 나누기' }));

      expect(
        await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' }),
      ).toBeVisible();
      expect(methods).toEqual([{ splitMethod: 'AUTO' }]);

      await advance(4000);
      const list = await screen.findByRole('list', { name: '회차 목록' });
      expect(
        within(list)
          .getAllByRole('article')
          .map((card) => card.getAttribute('aria-label')),
      ).toEqual(['1회차 선사', '2회차 고려', '3회차 조선']);
    });

    it('다시 나누기가 실패하면 앞의 회차 목록을 그대로 보여 주며 알린다', async () => {
      const statuses = [
        statusBody('DRAFT'),
        statusBody('SPLITTING'),
        { ...statusBody('DRAFT'), data: { ...statusBody('DRAFT').data, isSplitSucceeded: false } },
      ];
      const calls = { count: 0 };
      server.use(
        http.get('*/materials/:materialId/status', () => {
          const body = statuses[Math.min(calls.count, statuses.length - 1)];
          calls.count += 1;
          return HttpResponse.json(body);
        }),
      );
      answerDrafts(firstDraft);
      answerSplits();
      await renderSplitPage();
      const user = setup();

      const confirmDialog = await openRegenerate(user);
      await user.click(within(confirmDialog).getByRole('button', { name: '전체 다시 나누기' }));
      await screen.findByRole('heading', { name: '자료를 회차로 나누는 중이에요' });
      await advance(4000);

      expect(
        await screen.findByText('회차를 다시 나누지 못했어요. 앞의 회차 목록을 그대로 두었어요.'),
      ).toBeVisible();
      expect(screen.getAllByRole('article')).toHaveLength(2);
    });
  });
});
