import { act, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { describe, expect, it, vi } from 'vitest';

import {
  getDeleteMaterialMockHandler,
  getListMaterialsMockHandler,
  getUpdateMaterialMockHandler,
} from '@/shared/api/generated/material/material.msw';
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

    expect(screen.getByText('자료를 불러오는 중…')).toBeInTheDocument();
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

  it('다음 페이지가 실패해도 받은 목록은 두고, 다시 시도할 수 있다', async () => {
    const user = userEvent.setup();
    let failNext = true;
    server.use(
      getListMaterialsMockHandler(({ request }) => {
        const pageNumber = Number(new URL(request.url).searchParams.get('page'));
        if (pageNumber === 1 && failNext)
          throw HttpResponse.json(
            {
              result: 'ERROR',
              data: null,
              error: { status: 500, code: 'INTERNAL_ERROR', message: '서버 오류' },
            },
            { status: 500 },
          );
        return pageNumber === 0
          ? page([material({ materialId: 1, title: '첫 페이지 자료' })], 0, 2)
          : page([material({ materialId: 2, title: '둘째 페이지 자료' })], 1, 2);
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
