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

import { SampleBlankPage } from '@/pages/sample-blank/SampleBlankPage';
import { hasSeenTutorial, markTutorialSeen } from '@/shared/lib/tutorialSeen';
import { renderWithProviders } from '@/test/render';

// 짧은 두 문장으로 바꾼다. 첫 문장의 "다라", 둘째 문장의 "바"가 빈칸이다
vi.mock('@/pages/sample-trace/sampleStudy', () => ({
  SAMPLE_BLANK_STUDY: {
    sectionOrder: 1,
    sectionTitle: '기억의 3단계',
    lastOpenedSeq: 0,
    completed: false,
    sentences: [
      {
        sentenceId: 1,
        seq: 1,
        paragraphSeq: 1,
        text: '가나 다라',
        written: false,
        blanks: [{ start: 3, end: 5 }],
      },
      {
        sentenceId: 2,
        seq: 2,
        paragraphSeq: 1,
        text: '마바',
        written: false,
        blanks: [{ start: 1, end: 2 }],
      },
    ],
  },
}));

const renderPage = () => {
  const rootRoute = createRootRoute();
  const router = createRouter({
    routeTree: rootRoute.addChildren([
      createRoute({ getParentRoute: () => rootRoute, path: '/', component: () => <h1>시작</h1> }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/sample/blank',
        component: SampleBlankPage,
      }),
    ]),
    history: createMemoryHistory({ initialEntries: ['/sample/blank'] }),
  });
  renderWithProviders(<RouterProvider router={router} />);
  return router;
};

// 화면에 보이는(투명·aria-hidden이 아닌) 글자만 모은다
const visibleText = (element: Element) =>
  [...element.querySelectorAll('span, p')]
    .filter((node) => node.children.length === 0)
    .filter((node) => !node.closest('[aria-hidden="true"]') && !node.closest('.sr-only'))
    .map((node) => node.textContent)
    .join('');

const lines = () =>
  screen.getAllByRole('paragraph').filter((p) => p.closest('[data-tutorial="lines"]'));

describe('SampleBlankPage', () => {
  beforeEach(() => {
    window.localStorage.clear();
    markTutorialSeen('sample-blank');
  });

  it('처음 들어오면 빈칸 안내와 빈칸이 뚫린 예시 판을 보이고, 닫으면 샘플 판을 보인다', async () => {
    window.localStorage.clear();
    const user = userEvent.setup();
    renderPage();

    const dialog = await screen.findByRole('dialog', { name: '빈칸 필사 안내' });
    // 강조할 자리를 다음 프레임에 재고 카드를 그린다
    expect((await within(dialog).findAllByRole('listitem'))[0]).toHaveTextContent(
      '빈칸을 포함해서 필사해요.',
    );
    expect(within(dialog).getByRole('button', { name: '빈칸 필사 시작하기' })).toBeVisible();
    expect(screen.getByRole('heading', { name: /선사 시대부터 남북국 시대까지/ })).toBeVisible();
    // 예시 판은 첫 문장을 다 쓰고 둘째 문장을 쓰는 중이다. 아직 안 쓴 셋째 문장의 "고조선"은 빈칸이라 가려진다
    expect(visibleText(lines()[0])).toContain('뗀석기');
    expect(visibleText(lines()[2])).not.toContain('고조선');

    await user.keyboard('a');

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.getByRole('heading', { name: /기억의 3단계/ })).toBeVisible();
    expect(hasSeenTutorial('sample-blank')).toBe(true);
    expect(screen.getByRole('textbox', { name: '빈칸 필사할 글' })).toHaveFocus();
  });

  it('빈칸 단계 헤더와 빈칸 안내 문구를 보이고, 빈칸 정답은 보이지 않고 낭독기에 "빈칸"으로 읽힌다', async () => {
    renderPage();

    await screen.findByRole('heading', { name: /기억의 3단계/ });
    const steps = screen.getByRole('list', { name: '학습 단계' });
    expect(within(steps).getByText('빈칸')).toHaveAttribute('aria-current', 'step');
    expect(screen.getByText('빈칸을 포함해 전체 내용을 채워보세요.')).toBeVisible();

    const [first, second] = lines();
    expect(visibleText(first)).not.toContain('다');
    expect(visibleText(second)).not.toContain('바');
    expect(within(first).getByText('빈칸')).toHaveClass('sr-only');
    expect(within(second).getByText('빈칸')).toHaveClass('sr-only');
  });

  it('틀린 채로 다음 문장으로 넘어가도 정답을 보이지 않는다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    await user.keyboard('가나 마마');
    expect(visibleText(lines()[0])).toContain('마마');
    await user.click(screen.getByRole('button', { name: '다음 문장' }));

    const [first] = lines();
    expect(visibleText(first)).not.toContain('다라');
    expect(screen.getByText('2개').parentElement).toHaveTextContent('남은 문장');
  });

  it('맞게 친 문장은 정답이 보이고, 다 쓰면 빈칸 단계 완료 화면으로 간다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    await user.keyboard('가나 다라');
    expect(visibleText(lines()[0])).toContain('다라');
    await user.keyboard('마바');
    await user.click(screen.getByRole('button', { name: '완료하기' }));

    expect(await screen.findByRole('heading', { name: '빈칸 필사 단계를 마쳤어요' })).toBeVisible();
    expect(screen.getByText('내가 쓴 글자 수').parentElement).toHaveTextContent('7자');
  });

  it('나가기(✕)는 그만둘지 묻고, 회차 목록으로는 시작 화면으로 간다', async () => {
    const user = userEvent.setup();
    const router = renderPage();

    await user.click(await screen.findByRole('button', { name: '나가기' }));
    await user.click(screen.getByRole('button', { name: '회차 목록으로' }));

    await vi.waitFor(() => expect(router.state.location.pathname).toBe('/'));
  });
});
