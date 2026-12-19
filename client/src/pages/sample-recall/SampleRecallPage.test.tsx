import {
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  RouterProvider,
} from '@tanstack/react-router';
import { act, fireEvent, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { RECALL_END_DELAY_MS } from '@/features/transcription';
import { SampleRecallPage } from '@/pages/sample-recall/SampleRecallPage';
import { hasSeenTutorial, markTutorialSeen } from '@/shared/lib/tutorialSeen';
import { renderWithProviders } from '@/test/render';

vi.mock('@/pages/sample-trace/sampleStudy', () => ({
  SAMPLE_RECALL_STUDY: {
    sectionOrder: 1,
    sectionTitle: '기억의 3단계',
    keywords: ['부호화', '기억'],
    sentences: [
      { sentenceId: 1, seq: 1, paragraphSeq: 1, text: '기억은 인출의 단계다.' },
      { sentenceId: 2, seq: 2, paragraphSeq: 1, text: '부호화는 바꾸는 일이다.' },
      { sentenceId: 3, seq: 3, paragraphSeq: 2, text: '실마리가 없다.' },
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
        path: '/login',
        component: () => <h1>로그인</h1>,
      }),
      createRoute({
        getParentRoute: () => rootRoute,
        path: '/sample/recall',
        component: SampleRecallPage,
      }),
    ]),
    history: createMemoryHistory({ initialEntries: ['/sample/recall'] }),
  });
  renderWithProviders(<RouterProvider router={router} />);
  return router;
};

const input = () => screen.getByRole<HTMLTextAreaElement>('textbox', { name: '백지에 쓸 글' });

beforeEach(() => {
  window.localStorage.clear();
  markTutorialSeen('sample-recall');
});

afterEach(() => {
  vi.useRealTimers();
});

describe('SampleRecallPage', () => {
  it('처음 들어오면 두 쪽 안내를 예시 판 위에 보이고, 둘째 쪽은 힌트 창을 연 채 보인다. 다 닫으면 샘플 판에서 쓴다', async () => {
    window.localStorage.clear();
    const user = userEvent.setup();
    renderPage();

    const first = await screen.findByRole('dialog', { name: '백지 필사 안내' });
    const firstCards = await within(first).findAllByRole('listitem');
    expect(firstCards.map((card) => card.textContent)).toEqual([
      expect.stringContaining('원문 없이 떠올려 써요'),
      expect.stringContaining('막히면 힌트를 열어요'),
      expect.stringContaining('Enter로 다음 문장으로 가요'),
    ]);
    expect(within(first).getByRole('button', { name: '다음 설명 확인하기' })).toBeVisible();
    // 뒤 화면은 예시 판이다. 힌트 창은 닫혀 있다
    expect(screen.getByRole('heading', { name: /선사 시대부터 남북국 시대까지/ })).toBeVisible();
    expect(input()).toHaveValue('신석기 시대에는 빗살무늬 토기를');
    expect(input()).not.toHaveFocus();
    expect(screen.queryByRole('region', { name: '힌트' })).not.toBeInTheDocument();

    await user.keyboard('a');

    const second = screen.getByRole('dialog', { name: '백지 필사 안내' });
    const secondCards = await within(second).findAllByRole('listitem');
    expect(secondCards.map((card) => card.textContent)).toEqual([
      expect.stringContaining('핵심 키워드로 떠올려요'),
      expect.stringContaining('첫 자음으로 문장을 떠올려요'),
      expect.stringContaining('원문을 3초만 볼 수 있어요'),
    ]);
    expect(within(second).getByRole('button', { name: '백지 필사 시작하기' })).toBeVisible();
    const hint = screen.getByRole('region', { name: '힌트' });
    expect(within(hint).getByText('빗살무늬 토기')).toBeVisible();
    expect(hasSeenTutorial('sample-recall')).toBe(false);

    await user.keyboard('a');

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(hasSeenTutorial('sample-recall')).toBe(true);
    expect(screen.getByRole('heading', { name: /기억의 3단계/ })).toBeVisible();
    expect(screen.queryByRole('region', { name: '힌트' })).not.toBeInTheDocument();
    // 안내를 닫은 키는 치지 않고, 샘플 첫 문장 빈 칸에 포커스가 있다
    expect(input()).toHaveValue('');
    expect(input()).toHaveFocus();
  });

  it('백지 단계 헤더와 안내를 보이고 원문은 보이지 않는다. 입력 칸에 포커스가 있다', async () => {
    renderPage();

    await screen.findByRole('heading', { name: /기억의 3단계/ });
    const steps = screen.getByRole('list', { name: '학습 단계' });
    expect(within(steps).getByText('백지')).toHaveAttribute('aria-current', 'step');
    expect(screen.getByText('오타가 있어도 넘어가요. 다 쓴 뒤 원문과 비교해드려요.')).toBeVisible();
    expect(screen.queryByText('기억은 인출의 단계다.')).not.toBeInTheDocument();
    expect(input()).toHaveFocus();
  });

  it('Enter로 다음 문장, 쓴 줄을 누르면 쓴 글을 채운 채 다시 열고 커서를 옮겨 고칠 수 있다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    await user.keyboard('기억은 단계다.{Enter}');
    expect(input()).toHaveValue('');
    await user.click(screen.getByRole('button', { name: '기억은 단계다.' }));
    expect(input()).toHaveValue('기억은 단계다.');

    // 커서를 "기억은 " 뒤로 옮겨 빠뜨린 말을 넣는다
    input().setSelectionRange(4, 4);
    await user.keyboard('인출의 ');
    expect(input()).toHaveValue('기억은 인출의 단계다.');
  });

  it('지금 문장이 든 문단만 보인다. 다음 문단으로 가면 앞 문단 줄은 숨는다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    await user.keyboard('가{Enter}나');
    expect(screen.getByRole('button', { name: '가' })).toBeInTheDocument();
    await user.keyboard('{Enter}');
    expect(screen.queryByRole('button', { name: '가' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: '나' })).not.toBeInTheDocument();
    fireEvent.keyDown(screen.getByRole('slider'), { key: 'Home' });
    expect(input()).toHaveValue('가');
    expect(screen.getByRole('button', { name: '나' })).toBeInTheDocument();
  });

  it('한글 조합 중 Enter는 조합이 끝난 뒤 한 번만 다음 문장으로 넘긴다', async () => {
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    fireEvent.change(input(), { target: { value: '기억' } });
    fireEvent.keyDown(input(), { key: 'Enter', isComposing: true });
    fireEvent.compositionEnd(input());
    expect(input()).toHaveValue('');
    expect(input()).toHaveFocus();
    expect(screen.getAllByRole('button', { name: '기억' })).toHaveLength(1);
  });

  it('조합이 먼저 끝나고 Enter가 오는 순서(Safari)도 한 번만 넘긴다', async () => {
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    fireEvent.change(input(), { target: { value: '기억' } });
    fireEvent.compositionEnd(input());
    fireEvent.keyDown(input(), { key: 'Enter', keyCode: 229, isComposing: false });
    expect(input()).toHaveValue('');
    expect(screen.getAllByRole('button', { name: '기억' })).toHaveLength(1);
    expect(screen.queryByRole('button', { name: '쓰지 않은 문장' })).not.toBeInTheDocument();
  });

  it('조합을 끝낸 Enter가 한 번 더 와도(맥 Chrome) 한 문장만 넘긴다', async () => {
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    fireEvent.change(input(), { target: { value: '기억' } });
    fireEvent.keyDown(input(), { key: 'Enter', isComposing: true });
    fireEvent.compositionEnd(input());
    fireEvent.keyDown(input(), { key: 'Enter' });

    // 2번 문장에 머문다. 앞 줄은 1번 문장 하나뿐이다
    expect(input()).toHaveValue('');
    expect(screen.getByRole('button', { name: '기억' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: '쓰지 않은 문장' })).not.toBeInTheDocument();
  });

  it('마지막 문장에서 Enter는 넘기지 않고, 누르고 있는 Enter는 받지 않는다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    fireEvent.keyDown(input(), { key: 'Enter', repeat: true });
    expect(screen.queryByRole('button', { name: '쓰지 않은 문장' })).not.toBeInTheDocument();
    await user.keyboard('가{Enter}나{Enter}다{Enter}');
    expect(input()).toHaveValue('다');
  });

  it('붙여넣기는 막고 알린다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    await user.paste('기억은 인출의 단계다.');
    expect(input()).toHaveValue('');
    expect(
      await screen.findByText('붙여넣기를 사용할 수 없어요. 직접 필사해주세요.'),
    ).toBeVisible();
  });

  it('Shift+Tab은 막지 않아 키보드만으로 [완료하기]와 힌트 창에 닿는다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    await user.keyboard('{Shift>}{Tab}{/Shift}');
    expect(screen.getByRole('button', { name: '완료하기' })).toHaveFocus();
    await user.keyboard('{Shift>}{Tab}{/Shift}');
    expect(screen.getByRole('button', { name: /힌트/ })).toHaveFocus();
  });

  it('Tab으로 힌트 창을 열고 닫는다. 키워드와 첫 자음을 보인다', async () => {
    const user = userEvent.setup();
    renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    expect(screen.getByText('3번 남음')).toBeVisible();
    await user.keyboard('{Tab}');
    const panel = screen.getByRole('region', { name: '힌트' });
    expect(within(panel).getByText('부호화')).toBeVisible();
    expect(panel).toHaveTextContent('ㄱㅇㅇ ㅇㅊㅇ ㄷㄱㄷ.');
    expect(input()).toHaveFocus();
    await user.keyboard('{Tab}');
    expect(screen.queryByRole('region', { name: '힌트' })).not.toBeInTheDocument();
  });

  it('원문 3초 보기는 3초 동안 원문을 보이고 입력을 막는다. 3번 쓰면 누를 수 없다', async () => {
    vi.useFakeTimers();
    renderPage();
    await vi.waitFor(() => screen.getByRole('heading', { name: /기억의 3단계/ }));
    fireEvent.keyDown(input(), { key: 'Tab' });

    for (let count = 1; count <= 3; count++) {
      fireEvent.click(screen.getByRole('button', { name: '원문 3초 보기' }));
      expect(screen.getByText('기억은 인출의 단계다.')).toBeInTheDocument();
      expect(screen.getByText('부호화는 바꾸는 일이다.')).toBeInTheDocument();
      expect(input()).toHaveAttribute('readonly');
      act(() => {
        vi.advanceTimersByTime(3000);
      });
      expect(screen.queryByText('기억은 인출의 단계다.')).not.toBeInTheDocument();
      expect(input()).not.toHaveAttribute('readonly');
    }
    expect(screen.getByRole('button', { name: '원문 3초 보기' })).toBeDisabled();
    expect(screen.getByText('남은 원문 보기 0번')).toBeVisible();
  });

  it('원문 보기 동안은 다른 문장으로 가지 않는다', async () => {
    vi.useFakeTimers();
    renderPage();
    await vi.waitFor(() => screen.getByRole('heading', { name: /기억의 3단계/ }));
    fireEvent.change(input(), { target: { value: '기억' } });
    fireEvent.keyDown(input(), { key: 'Enter' });
    fireEvent.keyDown(input(), { key: 'Tab' });

    fireEvent.click(screen.getByRole('button', { name: '원문 3초 보기' }));
    fireEvent.click(screen.getByRole('button', { name: '기억' }));
    expect(input()).toHaveValue('');
    expect(screen.getByText('부호화는 바꾸는 일이다.')).toBeInTheDocument();
    act(() => {
      vi.advanceTimersByTime(3000);
    });
    fireEvent.click(screen.getByRole('button', { name: '기억' }));
    expect(input()).toHaveValue('기억');
  });

  it('완료하면 완료 화면을 잠깐 보인 뒤 결과를 보이고, 다시하기는 처음부터, 로그인하기는 로그인으로 간다', async () => {
    vi.useFakeTimers({ shouldAdvanceTime: true });
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });
    const router = renderPage();
    await screen.findByRole('heading', { name: /기억의 3단계/ });

    await user.keyboard('기억은 상실의 단계다.{Enter}{Enter}실마리가 없다');
    await user.click(screen.getByRole('button', { name: '완료하기' }));
    // 완료 화면(Figma 0.2.2.3.11): 세 단계 모두 마침, 회차, 쓴 글자 수
    expect(screen.getByRole('heading', { name: '백지 필사 단계를 마쳤어요' })).toHaveFocus();
    expect(screen.getAllByText('마침', { exact: false })).toHaveLength(3);
    expect(screen.getByText('1회차 · 기억의 3단계')).toBeVisible();
    expect(screen.getByText('내가 쓴 글자 수').parentElement).toHaveTextContent('19자');
    act(() => {
      vi.advanceTimersByTime(RECALL_END_DELAY_MS);
    });

    expect(await screen.findByRole('heading', { name: '백지 쓰기 결과' })).toBeVisible();
    expect(screen.getByText('2문장 · 19자')).toBeVisible();
    // 내가 쓴 글의 다른 어절은 빨강, 오답 노트의 내가 쓴 말은 회색이다
    const [writtenWord, noteWord] = screen.getAllByText('상실의');
    expect(writtenWord).toHaveClass('text-error');
    expect(noteWord).toHaveClass('text-tertiary');
    const notes = screen.getByRole('list', { name: '오답 노트' });
    expect(within(notes).getByText('인출의')).toHaveClass('text-error');
    expect(screen.getByText(/쓰지 않은 문장 1개/)).toBeVisible();

    await user.click(screen.getByRole('button', { name: '백지 다시하기' }));
    expect(input()).toHaveValue('');
    expect(screen.queryByRole('button', { name: '기억은 상실의 단계다.' })).not.toBeInTheDocument();

    await user.keyboard('가');
    await user.click(screen.getByRole('button', { name: '완료하기' }));
    act(() => {
      vi.advanceTimersByTime(RECALL_END_DELAY_MS);
    });
    await user.click(await screen.findByRole('link', { name: '로그인하기' }));
    await vi.waitFor(() => expect(router.state.location.pathname).toBe('/login'));
  });
});
