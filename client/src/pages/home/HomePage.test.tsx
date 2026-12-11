import { act, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { describe, expect, it, vi } from 'vitest';

import { getListMaterialsMockHandler } from '@/shared/api/generated/material/material.msw';
import type { MaterialListResponse, MaterialSummary } from '@/shared/api/generated/model';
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

const page = (
  content: MaterialSummary[],
  pageNumber = 0,
  totalPages = 1,
): MaterialListResponse => ({
  content,
  page: pageNumber,
  size: 20,
  totalElements: content.length,
  totalPages,
});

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
  material({ materialId: 3, title: '회계원리', status: 'SPLITTING', buttonState: null }),
];

const renderHome = (onSortChange = vi.fn()) =>
  renderWithProviders(<HomePage sort="RECENTLY_STUDIED" onSortChange={onSortChange} />);

describe('HomePage', () => {
  it('불러오는 동안 로딩을 보여 주고, 받으면 자료 카드를 그린다', async () => {
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();

    expect(screen.getByText('자료를 불러오는 중')).toBeInTheDocument();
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

  it('처리 중 카드의 버튼은 누를 수 없다', async () => {
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome();

    expect(await screen.findByRole('button', { name: '나누는 중' })).toBeDisabled();
  });

  it('정렬을 바꾸면 알린다', async () => {
    const user = userEvent.setup();
    const onSortChange = vi.fn();
    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    renderHome(onSortChange);

    await user.click(await screen.findByRole('button', { name: '정렬: 최근 학습 순' }));
    await user.click(screen.getByRole('menuitemradio', { name: '최근 추가 순' }));

    expect(onSortChange).toHaveBeenCalledWith('RECENTLY_ADDED');
  });

  it('목록 끝이 보이면 다음 페이지를 이어 붙인다', async () => {
    server.use(
      getListMaterialsMockHandler(({ request }) => {
        const pageNumber = Number(new URL(request.url).searchParams.get('page'));
        return pageNumber === 0
          ? page([material({ materialId: 1, title: '첫 페이지 자료' })], 0, 2)
          : page([material({ materialId: 2, title: '둘째 페이지 자료' })], 1, 2);
      }),
    );
    renderHome();
    await screen.findByRole('heading', { name: '첫 페이지 자료' });

    act(() => intersect());

    expect(await screen.findByRole('heading', { name: '둘째 페이지 자료' })).toBeVisible();
    expect(screen.getAllByRole('article')).toHaveLength(2);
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

    expect(await screen.findByRole('alert')).toHaveTextContent('자료를 불러오지 못했어요');

    server.use(getListMaterialsMockHandler(page(MATERIALS)));
    await user.click(screen.getByRole('button', { name: '다시 시도' }));

    expect(await screen.findByRole('heading', { name: '한국사_핵심정리' })).toBeVisible();
  });

  it('자료가 없으면 빈 상태를 보여 주고 정렬 메뉴는 숨긴다', async () => {
    server.use(getListMaterialsMockHandler(page([])));
    renderHome();

    expect(await screen.findByText('아직 넣은 자료가 없어요')).toBeVisible();
    expect(screen.queryByRole('button', { name: /정렬/ })).not.toBeInTheDocument();
  });
});
