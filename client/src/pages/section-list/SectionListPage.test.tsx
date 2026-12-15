import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { describe, expect, it } from 'vitest';

import { SectionListPage } from '@/pages/section-list/SectionListPage';
import type { GetSections200 } from '@/shared/api/generated/model/getSections200';
import type { StepStatus } from '@/shared/api/generated/model/stepStatus';
import { getGetSectionsMockHandler } from '@/shared/api/generated/section/section.msw';
import { renderWithProviders } from '@/test/render';
import { server } from '@/test/server';

const section = (
  sectionOrder: number,
  title: string,
  [typing, blanks, recall]: [StepStatus, StepStatus, StepStatus],
) => ({
  sectionId: 100 + sectionOrder,
  sectionOrder,
  title,
  keywords: ['키워드'],
  charCount: 1240,
  estimatedMinutes: 12,
  steps: [
    { activity: 'TYPING' as const, status: typing },
    { activity: 'BLANKS' as const, status: blanks },
    { activity: 'RECALL' as const, status: recall },
  ],
});

const NONE: [StepStatus, StepStatus, StepStatus] = ['NOT_STARTED', 'NOT_STARTED', 'NOT_STARTED'];

const sectionsOf = (...sections: ReturnType<typeof section>[]): NonNullable<GetSections200> => ({
  materialTitle: '한국사 핵심정리',
  sectionCount: sections.length,
  charCount: 5582,
  estimatedMinutes: 40,
  sections,
});

const renderPage = () => {
  const rootRoute = createRootRoute();
  const router = createRouter({
    routeTree: rootRoute.addChildren([
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/materials/$materialId',
        component: () => <SectionListPage materialId={12} />,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/materials/$materialId/split',
        component: () => <h1>회차 나누기</h1>,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/sections/$sectionId/trace',
        component: () => <h1>따라 쓰기</h1>,
      }),
    ]),
    history: createMemoryHistory({ initialEntries: ['/materials/12'] }),
  });
  return { router, ...renderWithProviders(<RouterProvider router={router} />) };
};

const card = (name: string) => screen.getByRole('article', { name });

describe('SectionListPage', () => {
  it('처음 시작이면 안내 문구와 합계를 보이고 첫 회차의 따라쓰기를 갈 단계로 보인다', async () => {
    server.use(
      getGetSectionsMockHandler(
        sectionsOf(section(1, '선사 시대', NONE), section(2, '고려시대', NONE)),
      ),
    );
    renderPage();

    expect(
      await screen.findByText('아직 한국사 핵심정리를 시작하지 않았어요. 1회차부터 시작해볼까요?'),
    ).toBeVisible();
    expect(screen.getByText('5,582자')).toBeVisible();
    expect(screen.getByText('약 40분')).toBeVisible();

    const first = within(card('1회차 선사 시대'));
    expect(first.getByRole('button', { name: '시작하기' })).not.toHaveAttribute('aria-disabled');
    expect(first.getByText('따라쓰기')).toHaveTextContent('따라쓰기 진행 중');
    expect(within(card('2회차 고려시대')).getByText('따라쓰기')).toHaveTextContent(
      '따라쓰기 시작 전',
    );
  });

  it('돌아왔을 때는 단계 상태대로 버튼과 칩을 보이고 안내 문구를 그리지 않는다', async () => {
    server.use(
      getGetSectionsMockHandler(
        sectionsOf(
          section(1, '선사 시대', ['COMPLETED', 'COMPLETED', 'COMPLETED']),
          section(2, '고려시대', ['IN_PROGRESS', 'NOT_STARTED', 'NOT_STARTED']),
          section(3, '조선시대', NONE),
        ),
      ),
    );
    renderPage();

    const first = within(await screen.findByRole('article', { name: '1회차 선사 시대' }));
    expect(first.getByRole('button', { name: '다시하기' })).toBeVisible();
    expect(first.getByText('백지')).toHaveTextContent('백지 완료');
    expect(
      within(card('2회차 고려시대')).getByRole('button', { name: '이어서 하기' }),
    ).toBeVisible();
    expect(within(card('3회차 조선시대')).getByRole('button', { name: '시작하기' })).toBeVisible();
    expect(screen.queryByText(/시작하지 않았어요/)).not.toBeInTheDocument();
  });

  it('따라쓰기로 가는 버튼은 그 회차의 따라 쓰기로 자료 id를 싣고 간다', async () => {
    const user = userEvent.setup();
    server.use(getGetSectionsMockHandler(sectionsOf(section(1, '선사 시대', NONE))));
    const { router } = renderPage();

    await user.click(
      within(await screen.findByRole('article', { name: '1회차 선사 시대' })).getByRole('button', {
        name: '시작하기',
      }),
    );

    expect(await screen.findByRole('heading', { name: '따라 쓰기' })).toBeVisible();
    expect(router.state.location.pathname).toBe('/sections/101/trace');
    expect(router.state.location.search).toEqual({ materialId: 12 });
  });

  it('빈칸·백지로 가는 버튼은 화면이 없어 눌러도 가지 않는다', async () => {
    const user = userEvent.setup();
    server.use(
      getGetSectionsMockHandler(
        sectionsOf(section(1, '선사 시대', ['COMPLETED', 'IN_PROGRESS', 'NOT_STARTED'])),
      ),
    );
    const { router } = renderPage();

    const button = within(
      await screen.findByRole('article', { name: '1회차 선사 시대' }),
    ).getByRole('button', { name: '이어서 하기' });
    expect(button).toHaveAttribute('aria-disabled', 'true');
    await user.click(button);
    expect(router.state.location.pathname).toBe('/materials/12');
  });

  it('확정 전 자료면 회차 나누기로 보낸다', async () => {
    server.use(
      http.get('*/materials/:materialId/sections', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { code: 'MATERIAL_NOT_CONFIRMED', message: '확정 전', data: null },
          },
          { status: 409 },
        ),
      ),
    );
    const { router } = renderPage();

    expect(await screen.findByRole('heading', { name: '회차 나누기' })).toBeVisible();
    expect(router.state.location.pathname).toBe('/materials/12/split');
  });

  it('없는 자료면 없는 화면을 보인다', async () => {
    server.use(
      http.get('*/materials/:materialId/sections', () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { code: 'DEFAULT_NOT_FOUND', message: '찾을 수 없어요', data: null },
          },
          { status: 404 },
        ),
      ),
    );
    renderPage();

    expect(await screen.findByRole('heading', { name: '페이지를 찾을 수 없어요' })).toBeVisible();
  });

  it('불러오지 못하면 다시 시도로 다시 묻는다', async () => {
    const calls = { count: 0 };
    server.use(
      http.get('*/materials/:materialId/sections', () => {
        calls.count += 1;
        if (calls.count === 1) return HttpResponse.json({}, { status: 500 });
        return HttpResponse.json({
          result: 'SUCCESS',
          data: sectionsOf(section(1, '선사 시대', NONE)),
          error: null,
        });
      }),
    );
    renderPage();

    await userEvent.click(await screen.findByRole('button', { name: '다시 시도' }));

    expect(await screen.findByRole('article', { name: '1회차 선사 시대' })).toBeVisible();
  });
});
