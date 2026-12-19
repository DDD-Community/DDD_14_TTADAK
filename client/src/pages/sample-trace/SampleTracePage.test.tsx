import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { SampleTracePage } from '@/pages/sample-trace/SampleTracePage';
import { hasSeenTutorial, markTutorialSeen } from '@/shared/lib/tutorialSeen';
import { renderWithProviders } from '@/test/render';

// 끝까지 치는 테스트를 짧게 하려고 한 문장짜리 샘플로 바꾼다.
vi.mock('@/pages/sample-trace/sampleStudy', () => ({
  SAMPLE_TRACE_STUDY: {
    sectionOrder: 1,
    sectionTitle: '기억의 3단계',
    lastOpenedSeq: 0,
    completed: false,
    sentences: [{ sentenceId: 1, seq: 1, paragraphSeq: 1, text: '가나', written: false }],
  },
}));

const renderPage = () => {
  const rootRoute = createRootRoute();
  const router = createRouter({
    routeTree: rootRoute.addChildren([
      createRoute({ getParentRoute: () => rootRoute, path: '/', component: () => <h1>시작</h1> }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/sample/trace',
        component: SampleTracePage,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/sample/blank',
        component: () => <h1>빈칸</h1>,
      }),
    ]),
    history: createMemoryHistory({ initialEntries: ['/sample/trace'] }),
  });
  renderWithProviders(<RouterProvider router={router} />);
  return router;
};

describe('SampleTracePage', () => {
  beforeEach(() => window.localStorage.clear());

  it('로그인 버튼과 지금 학습 단계가 있는 헤더, 샘플 회차를 보여 준다', async () => {
    markTutorialSeen('sample-trace');
    renderPage();

    expect(await screen.findByRole('heading', { name: /기억의 3단계/ })).toBeVisible();
    expect(screen.getByRole('button', { name: '로그인' })).toBeVisible();
    const steps = screen.getByRole('list', { name: '학습 단계' });
    expect(within(steps).getByText('따라쓰기')).toHaveAttribute('aria-current', 'step');
  });

  it('내 자료 따라 쓰기 안내를 봤어도 샘플의 처음 안내는 따로 보이고, 닫으면 남긴다', async () => {
    markTutorialSeen('trace');
    const user = userEvent.setup();
    renderPage();

    const start = await screen.findByRole('button', { name: '따라쓰기 시작하기' });
    await user.click(start);

    expect(hasSeenTutorial('sample-trace')).toBe(true);
  });

  describe('나가기(✕)', () => {
    beforeEach(() => markTutorialSeen('sample-trace'));

    it('그만둘지 묻고, 계속 쓰기를 누르면 닫고 입력 칸으로 돌아간다', async () => {
      const user = userEvent.setup();
      renderPage();

      await user.click(await screen.findByRole('button', { name: '나가기' }));
      expect(screen.getByRole('dialog', { name: '학습을 그만둘까요?' })).toBeVisible();

      await user.click(screen.getByRole('button', { name: '계속 쓰기' }));
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
      await vi.waitFor(() => expect(screen.getByLabelText('따라 쓸 글')).toHaveFocus());
    });

    it('회차 목록으로를 누르면 샘플은 목록이 없어 시작 화면으로 간다', async () => {
      const user = userEvent.setup();
      const router = renderPage();

      await user.click(await screen.findByRole('button', { name: '나가기' }));
      await user.click(screen.getByRole('button', { name: '회차 목록으로' }));

      expect(await screen.findByRole('heading', { name: '시작' })).toBeVisible();
      expect(router.state.location.pathname).toBe('/');
    });
  });

  it('다 쓰고 완료하면 쓴 글자 수를 보이고, 회차 목록으로 버튼 없이 샘플 빈칸 필사로 잇는다', async () => {
    markTutorialSeen('sample-trace');
    const user = userEvent.setup();
    const router = renderPage();

    await screen.findByRole('heading', { name: /기억의 3단계/ });
    await user.keyboard('가나');
    await user.click(screen.getByRole('button', { name: '완료하기' }));

    expect(await screen.findByRole('heading', { name: '따라 쓰기 단계를 마쳤어요' })).toBeVisible();
    expect(screen.getByText('내가 쓴 글자 수').parentElement).toHaveTextContent('2자');
    expect(screen.queryByRole('button', { name: '회차 목록으로' })).not.toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: '빈칸 필사 시작하기' }));
    await vi.waitFor(() => expect(router.state.location.pathname).toBe('/sample/blank'));
  });
});
