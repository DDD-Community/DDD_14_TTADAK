import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { act, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { delay, http, HttpResponse } from 'msw';
import { afterEach, describe, expect, it, vi } from 'vitest';

import { useAuthStore } from '@/features/auth';
import { getLogoutMockHandler } from '@/shared/api/generated/auth/auth.msw';
import {
  getDeleteMaterialMockHandler,
  getListMaterialsMockHandler,
  getUpdateMaterialMockHandler,
} from '@/shared/api/generated/material/material.msw';
import type {
  MaterialListResponse,
  MaterialSort,
  MaterialSummary,
} from '@/shared/api/generated/model';
import { intersect } from '@/test/intersection-observer';
import { renderWithProviders } from '@/test/render';
import { server } from '@/test/server';

import { HomePage } from '@/pages/home/HomePage';

const material = (overrides: Partial<MaterialSummary>): MaterialSummary => ({
  materialId: 1,
  title: '한국사_핵심정리',
  status: 'CONFIRMED',
  sectionCount: 4,
  charCount: 12400,
  completedSectionCount: 0,
  buttonState: 'START',
  lastStudiedAt: null,
  createdAt: '2026-12-10T09:00:00Z',
  ...overrides,
});

const page = (content: MaterialSummary[], hasNext = false): MaterialListResponse => ({
  content,
  hasNext,
});

const STUDIED_AT = '2026-12-10T09:00:00Z';

const MATERIALS = [
  material({
    materialId: 1,
    title: '한국사_핵심정리',
    buttonState: 'CONTINUE',
    completedSectionCount: 1,
    lastStudiedAt: '2026-12-10T09:00:00Z',
  }),
  material({
    materialId: 2,
    title: '행정법 총론',
    buttonState: 'CONTINUE',
    completedSectionCount: 2,
    lastStudiedAt: '2026-12-09T09:00:00Z',
  }),
  material({ materialId: 3, title: '회계원리', status: 'SPLITTING', buttonState: 'PROCESSING' }),
];

type RenderHomeOptions = { sort?: MaterialSort; onSortChange?: (sort: MaterialSort) => void };

// pages는 app의 라우터를 쓸 수 없어, 홈과 로그인 자리만 있는 라우터를 만든다.
const renderHome = ({
  sort = 'RECENTLY_STUDIED',
  onSortChange = vi.fn(),
}: RenderHomeOptions = {}) => {
  const rootRoute = createRootRoute();
  const router = createRouter({
    routeTree: rootRoute.addChildren([
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/',
        component: () => <HomePage sort={sort} onSortChange={onSortChange} />,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/login',
        component: () => <h1>로그인</h1>,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/upload',
        component: () => <h1>자료 넣기 화면</h1>,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/materials/$materialId',
        component: () => <h1>회차 목록</h1>,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/materials/$materialId/split',
        component: () => <h1>회차 나누기</h1>,
      }),
    ]),
    history: createMemoryHistory({ initialEntries: ['/'] }),
  });
  return { router, ...renderWithProviders(<RouterProvider router={router} />) };
};

afterEach(() => {
  useAuthStore.getState().clearTokens();
});

describe('HomePage', () => {
  it('불러오는 동안 로딩을 보여 주고, 받으면 자료 카드를 그린다', async () => {
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();

    expect(await screen.findByText('자료를 불러오는 중…')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /정렬/ })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: '자료 넣기' })).toBeInTheDocument();
    expect(await screen.findByRole('heading', { level: 2, name: '한국사_핵심정리' })).toBeVisible();
    expect(screen.getByRole('heading', { level: 1, name: '내 자료' })).toBeInTheDocument();
    expect(screen.getAllByRole('article')).toHaveLength(3);
  });

  it('최근 학습한 자료 하나만 주 버튼으로 강조한다', async () => {
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();

    const [first, second] = await screen.findAllByRole('article');
    expect(within(first).getByRole('button', { name: '이어서 하기' })).toHaveClass('bg-brand');
    expect(within(second).getByRole('button', { name: '이어서 하기' })).not.toHaveClass('bg-brand');
  });

  it('다른 카드를 누르면 그 카드를 강조한다', async () => {
    const user = userEvent.setup();
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();
    const [first, second] = await screen.findAllByRole('article');

    await user.click(within(second).getByText('4회차 · 12,400자'));

    expect(within(second).getByRole('button', { name: '이어서 하기' })).toHaveClass('bg-brand');
    expect(within(second).getByRole('button', { name: '행정법 총론' })).toHaveAttribute(
      'aria-current',
      'true',
    );
    expect(within(first).getByRole('button', { name: '이어서 하기' })).not.toHaveClass('bg-brand');
  });

  it('⋯ 메뉴를 여는 것은 고르기로 치지 않는다', async () => {
    const user = userEvent.setup();
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();

    await user.click(await screen.findByRole('button', { name: '행정법 총론 더보기' }));

    expect(screen.getByRole('button', { name: '행정법 총론' })).not.toHaveAttribute('aria-current');
  });

  // 눌리는 카드 버튼은 모두 다른 화면으로 가서, 버튼이 고르지 않는지는 화면에서 볼 수 없다.
  it('키보드로는 제목에서 고른다', async () => {
    const user = userEvent.setup();
    server.use(
      getListMaterialsMockHandler(
        page([
          material({ materialId: 1, title: '한국사_핵심정리', lastStudiedAt: STUDIED_AT }),
          material({
            materialId: 4,
            title: '행정법 총론',
            status: 'FAILED',
            buttonState: 'VIEW_DETAIL',
          }),
        ]),
      ),
    );
    renderHome();
    const [, second] = await screen.findAllByRole('article');
    const title = within(second).getByRole('button', { name: '행정법 총론' });
    expect(title).not.toHaveAttribute('aria-current');

    title.focus();
    await user.keyboard('{Enter}');
    expect(title).toHaveAttribute('aria-current', 'true');
  });

  it.each([
    ['START', '시작하기'],
    ['CONTINUE', '이어서 하기'],
    ['RESTART', '다시 하기'],
  ] as const)(
    '확정한 자료의 %s 버튼을 누르면 그 자료의 회차 목록으로 간다',
    async (buttonState, label) => {
      const user = userEvent.setup();
      server.use(getListMaterialsMockHandler(page([material({ materialId: 7, buttonState })])));
      const { router } = renderHome();

      await user.click(await screen.findByRole('button', { name: label }));

      expect(await screen.findByRole('heading', { name: '회차 목록' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/materials/7');
    },
  );

  it.each([
    ['FAILED', 'VIEW_DETAIL', '자세히 보기'],
    ['DRAFT', 'CONFIRM', '확정하기'],
  ] as const)(
    '%s 자료의 %s 버튼을 누르면 그 자료의 회차 나누기로 간다',
    async (status, buttonState, label) => {
      const user = userEvent.setup();
      server.use(
        getListMaterialsMockHandler(page([material({ materialId: 7, status, buttonState })])),
      );
      const { router } = renderHome();

      await user.click(await screen.findByRole('button', { name: label }));

      expect(await screen.findByRole('heading', { name: '회차 나누기' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/materials/7/split');
    },
  );

  it('학습 기록이 없으면 60개까지만 더 받는다', async () => {
    let requests = 0;
    server.use(
      getListMaterialsMockHandler(() => {
        const start = requests++ * 20;
        const content = Array.from({ length: 20 }, (_, i) =>
          material({ materialId: start + i + 1, title: `자료 ${start + i + 1}` }),
        );
        return page(content, true);
      }),
    );
    renderHome();

    expect(await screen.findByText('자료 60', {}, { timeout: 5000 })).toBeInTheDocument();
    await act(() => new Promise((resolve) => setTimeout(resolve, 50)));
    expect(requests).toBe(3);
  });

  it('처리 중 카드는 고를 수 없다', async () => {
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();

    expect(await screen.findByRole('heading', { name: '회계원리' })).toBeVisible();
    expect(screen.queryByRole('button', { name: '회계원리' })).not.toBeInTheDocument();
  });

  it('정렬과 상관없이 가장 최근에 학습한 자료를 강조한다', async () => {
    // 이름 순 목록에는 더 예전에 학습한 자료만 있고, 최근 학습 순은 둘째 페이지에서야 학습 기록이 나온다.
    const older = material({
      materialId: 2,
      title: '행정법 총론',
      lastStudiedAt: '2026-12-01T09:00:00Z',
    });
    const latest = material({ materialId: 1, lastStudiedAt: STUDIED_AT });
    server.use(
      getListMaterialsMockHandler(({ request }) => {
        const params = new URL(request.url).searchParams;
        if (params.get('sort') === 'TITLE') return page([older, latest]);
        return params.get('page') === '1'
          ? page([material({ materialId: 3, title: '새 자료' })], true)
          : page([latest, older]);
      }),
    );
    renderHome({ sort: 'TITLE' });

    await waitFor(() =>
      expect(screen.getByRole('button', { name: '한국사_핵심정리' })).toHaveAttribute(
        'aria-current',
        'true',
      ),
    );
    expect(screen.getByRole('button', { name: '행정법 총론' })).not.toHaveAttribute('aria-current');
  });

  it('처리 중 카드의 버튼은 누를 수 없다', async () => {
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();

    expect(await screen.findByRole('button', { name: '나누는 중' })).toBeDisabled();
  });

  it('정렬을 바꾸면 알린다', async () => {
    const user = userEvent.setup();
    const onSortChange = vi.fn();
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome({ onSortChange });

    await user.click(await screen.findByRole('button', { name: '정렬: 최근 학습 순' }));
    await user.click(screen.getByRole('menuitemradio', { name: '최근 추가 순' }));

    expect(onSortChange).toHaveBeenCalledWith('RECENTLY_ADDED');
  });

  it('목록 끝이 보이면 다음 페이지를 이어 붙인다', async () => {
    server.use(
      getListMaterialsMockHandler(({ request }) => {
        const pageNumber = Number(new URL(request.url).searchParams.get('page'));
        return pageNumber === 1
          ? page(
              [material({ materialId: 1, title: '첫 페이지 자료', lastStudiedAt: STUDIED_AT })],
              true,
            )
          : page([material({ materialId: 2, title: '둘째 페이지 자료' })]);
      }),
    );
    renderHome();
    await screen.findByRole('heading', { name: '첫 페이지 자료' });

    act(() => intersect());

    expect(await screen.findByRole('heading', { name: '둘째 페이지 자료' })).toBeVisible();
    expect(screen.getAllByRole('article')).toHaveLength(2);
  });

  it('다음 페이지가 실패해도 받은 목록은 두고, 다시 시도할 수 있다', async () => {
    const user = userEvent.setup();
    let failNext = true;
    server.use(
      getListMaterialsMockHandler(({ request }) => {
        const pageNumber = Number(new URL(request.url).searchParams.get('page'));
        if (pageNumber === 2 && failNext)
          throw HttpResponse.json(
            {
              result: 'ERROR',
              data: null,
              error: { status: 500, code: 'INTERNAL_ERROR', message: '서버 오류' },
            },
            { status: 500 },
          );
        return pageNumber === 1
          ? page(
              [material({ materialId: 1, title: '첫 페이지 자료', lastStudiedAt: STUDIED_AT })],
              true,
            )
          : page([material({ materialId: 2, title: '둘째 페이지 자료' })]);
      }),
    );
    renderHome();
    await screen.findByRole('heading', { name: '첫 페이지 자료' });

    act(() => intersect());

    expect(await screen.findByText('더 불러오지 못했어요')).toBeVisible();
    expect(screen.getByRole('heading', { name: '첫 페이지 자료' })).toBeVisible();

    failNext = false;
    await user.click(screen.getByRole('button', { name: '다시 시도' }));

    expect(await screen.findByRole('heading', { name: '둘째 페이지 자료' })).toBeVisible();
  });

  it('조회에 실패하면 알리고 다시 시도할 수 있다', async () => {
    const user = userEvent.setup();
    server.use(
      http.get('*/materials', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { status: 500, code: 'INTERNAL_ERROR', message: '서버 오류' },
          },
          { status: 500 },
        ),
      ),
    );
    renderHome();

    const alert = await screen.findByRole('alert');
    expect(alert).toHaveTextContent('자료를 불러오지 못했어요');
    expect(alert).toHaveTextContent('인터넷 연결을 확인하고 다시 시도해 주세요.');
    expect(screen.getByRole('button', { name: /정렬/ })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: '자료 넣기' })).toBeInTheDocument();

    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    await user.click(screen.getByRole('button', { name: '다시 시도' }));

    expect(await screen.findByRole('heading', { name: '한국사_핵심정리' })).toBeVisible();
  });

  it('자료가 없으면 빈 상태를 보여 주고 정렬 메뉴는 숨긴다', async () => {
    server.use(getListMaterialsMockHandler(page([])));
    renderHome();

    expect(await screen.findByText('아직 넣은 자료가 없어요')).toBeVisible();
    expect(screen.getByText('자료를 넣으면 회차로 나눠 필사할 수 있어요')).toBeVisible();
    expect(screen.queryByRole('button', { name: /정렬/ })).not.toBeInTheDocument();
    // 빈 화면에는 가운데의 [자료 넣기] 하나만 있다.
    expect(screen.getAllByRole('link', { name: '자료 넣기' })).toHaveLength(1);
  });

  it.each([
    ['빈 화면', [], '아직 넣은 자료가 없어요'],
    ['목록 화면', MATERIALS, '행정법 총론'],
  ])('%s의 [자료 넣기]를 누르면 /upload로 간다', async (_, content, loadedText) => {
    server.use(getListMaterialsMockHandler(page(content)));
    const user = userEvent.setup();
    const { router } = renderHome();
    // 로딩 중에도 링크가 있어, 받은 화면이 보인 뒤에 누른다.
    await screen.findByText(loadedText);

    await user.click(await screen.findByRole('link', { name: '자료 넣기' }));

    expect(await screen.findByRole('heading', { name: '자료 넣기 화면' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/upload');
  });

  describe('이름 바꾸기', () => {
    const openRename = async (user: ReturnType<typeof userEvent.setup>) => {
      await user.click(await screen.findByRole('button', { name: '한국사_핵심정리 더보기' }));
      await user.click(screen.getByRole('menuitem', { name: '이름 바꾸기' }));
      return screen.getByRole('dialog', { name: '자료 이름 바꾸기' });
    };

    it('지금 이름을 채워 열고, 바꾸지 않으면 저장할 수 없다', async () => {
      const user = userEvent.setup();
      server.use(getListMaterialsMockHandler(page(MATERIALS)));
      renderHome();

      const dialog = await openRename(user);

      expect(within(dialog).getByRole('textbox', { name: '자료 이름' })).toHaveValue(
        '한국사_핵심정리',
      );
      expect(within(dialog).getByRole('button', { name: '저장' })).toBeDisabled();
    });

    it('비우고 저장하면 오류를 보이고 요청하지 않는다', async () => {
      const user = userEvent.setup();
      const onUpdate = vi.fn();
      server.use(
        getListMaterialsMockHandler(page(MATERIALS)),
        getUpdateMaterialMockHandler(onUpdate),
      );
      renderHome();

      const dialog = await openRename(user);
      await user.clear(within(dialog).getByRole('textbox', { name: '자료 이름' }));
      await user.click(within(dialog).getByRole('button', { name: '저장' }));

      expect(within(dialog).getByText('이름을 입력해 주세요')).toBeVisible();
      expect(onUpdate).not.toHaveBeenCalled();
    });

    it('저장하면 앞뒤 공백을 빼고 보내고, 닫은 뒤 목록을 다시 받는다', async () => {
      const user = userEvent.setup();
      const bodies: unknown[] = [];
      let renamed = false;
      server.use(
        getListMaterialsMockHandler(() =>
          page(
            renamed
              ? [{ ...MATERIALS[0], title: '한국사 요약' }, ...MATERIALS.slice(1)]
              : MATERIALS,
          ),
        ),
        getUpdateMaterialMockHandler(async ({ request, params }) => {
          bodies.push({ id: params.materialId, body: await request.json() });
          renamed = true;
          return { materialId: 1, title: '한국사 요약' };
        }),
      );
      renderHome();

      const dialog = await openRename(user);
      const input = within(dialog).getByRole('textbox', { name: '자료 이름' });
      await user.clear(input);
      await user.type(input, '  한국사 요약  {Enter}');

      expect(await screen.findByRole('heading', { name: '한국사 요약' })).toBeVisible();
      expect(bodies).toEqual([{ id: '1', body: { title: '한국사 요약' } }]);
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });

    it('실패하면 창을 열어 두고 서버 메시지를 보인다', async () => {
      const user = userEvent.setup();
      server.use(
        getListMaterialsMockHandler(page(MATERIALS)),
        http.patch('*/materials/:materialId', () =>
          HttpResponse.json(
            {
              result: 'ERROR',
              data: null,
              error: { status: 404, code: 'MATERIAL_NOT_FOUND', message: '자료를 찾을 수 없어요' },
            },
            { status: 404 },
          ),
        ),
      );
      renderHome();

      const dialog = await openRename(user);
      await user.type(within(dialog).getByRole('textbox', { name: '자료 이름' }), '2');
      await user.click(within(dialog).getByRole('button', { name: '저장' }));

      expect(await within(dialog).findByText('자료를 찾을 수 없어요')).toBeVisible();
      expect(dialog).toBeVisible();
    });
  });

  describe('삭제', () => {
    const openDelete = async (user: ReturnType<typeof userEvent.setup>) => {
      await user.click(await screen.findByRole('button', { name: '한국사_핵심정리 더보기' }));
      await user.click(screen.getByRole('menuitem', { name: '삭제' }));
      return screen.getByRole('dialog', { name: '자료를 삭제할까요?' });
    };

    it('확인하면 지우고, 목록을 다시 받은 뒤 알린다', async () => {
      const user = userEvent.setup();
      const deleted: string[] = [];
      server.use(
        getListMaterialsMockHandler(() =>
          page(MATERIALS.filter((m) => !deleted.includes(String(m.materialId)))),
        ),
        getDeleteMaterialMockHandler(({ params }) => {
          deleted.push(params.materialId);
        }),
      );
      renderHome();

      const dialog = await openDelete(user);
      expect(dialog).toHaveTextContent('이 자료와 필사 기록이 모두 지워져요. 되돌릴 수 없어요.');
      await user.click(within(dialog).getByRole('button', { name: '삭제' }));

      expect(await screen.findByText('자료를 삭제했어요')).toBeVisible();
      expect(deleted).toEqual(['1']);
      expect(screen.queryByRole('heading', { name: '한국사_핵심정리' })).not.toBeInTheDocument();
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });

    it('취소하면 지우지 않는다', async () => {
      const user = userEvent.setup();
      const onDelete = vi.fn();
      server.use(
        getListMaterialsMockHandler(page(MATERIALS)),
        getDeleteMaterialMockHandler(onDelete),
      );
      renderHome();

      const dialog = await openDelete(user);
      await user.click(within(dialog).getByRole('button', { name: '취소' }));

      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
      expect(onDelete).not.toHaveBeenCalled();
    });

    it('실패하면 창을 열어 두고 서버 메시지를 토스트로 알린다', async () => {
      const user = userEvent.setup();
      server.use(
        getListMaterialsMockHandler(page(MATERIALS)),
        http.delete('*/materials/:materialId', () =>
          HttpResponse.json(
            {
              result: 'ERROR',
              data: null,
              error: { status: 404, code: 'MATERIAL_NOT_FOUND', message: '자료를 찾을 수 없어요' },
            },
            { status: 404 },
          ),
        ),
      );
      renderHome();

      const dialog = await openDelete(user);
      await user.click(within(dialog).getByRole('button', { name: '삭제' }));

      expect(await screen.findByText('자료를 찾을 수 없어요')).toBeVisible();
      expect(dialog).toBeVisible();
    });
  });
});

describe('HomePage 로그아웃', () => {
  const failingLogout = http.post('*/auth/logout', () =>
    HttpResponse.json(
      {
        result: 'ERROR',
        data: null,
        error: { status: 500, code: 'DEFAULT_INTERNAL_ERROR', message: '서버 오류' },
      },
      { status: 500 },
    ),
  );

  it.each([
    ['성공하면', getLogoutMockHandler()],
    ['실패해도', failingLogout],
  ])('로그아웃 요청이 %s 토큰을 지우고 로그인 화면으로 간다', async (_, logoutHandler) => {
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(getListMaterialsMockHandler(page(MATERIALS)), logoutHandler);
    const user = userEvent.setup();
    const { router } = renderHome();

    await user.click(await screen.findByRole('button', { name: '로그아웃' }));

    expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/login');
    expect(useAuthStore.getState().refreshToken).toBeNull();
  });

  it('요청 중에 다시 눌러도 한 번만 보낸다', async () => {
    let requests = 0;
    useAuthStore.getState().setTokens({ accessToken: 'access', refreshToken: 'refresh' });
    server.use(
      getListMaterialsMockHandler(page(MATERIALS)),
      getLogoutMockHandler(async () => {
        requests += 1;
        await delay(100);
      }),
    );
    const user = userEvent.setup();
    renderHome();
    const button = await screen.findByRole('button', { name: '로그아웃' });

    await user.click(button);
    await user.click(button);

    expect(await screen.findByRole('heading', { name: '로그인' })).toBeInTheDocument();
    expect(requests).toBe(1);
  });
});
