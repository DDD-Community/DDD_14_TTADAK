import { QueryClientProvider } from '@tanstack/react-query';
import { act, renderHook, waitFor } from '@testing-library/react';
import type { ReactNode } from 'react';
import { describe, expect, it } from 'vitest';

import { getListMaterialsMockHandler } from '@/shared/api/generated/material/material.msw';
import type { MaterialSummary } from '@/shared/api/generated/model';
import { createTestQueryClient } from '@/test/render';
import { server } from '@/test/server';

import { MATERIAL_PAGE_SIZE, useMaterialList } from '@/features/material/api/material-list';

const material = (materialId: number): MaterialSummary => ({
  materialId,
  title: `자료 ${materialId}`,
  status: 'CONFIRMED',
  sectionCount: 3,
  charCount: 1000,
  completedSectionCount: 0,
  buttonState: 'START',
  lastStudiedAt: null,
  createdAt: '2026-12-10T09:00:00Z',
});

const wrapper = ({ children }: { children: ReactNode }) => (
  <QueryClientProvider client={createTestQueryClient()}>{children}</QueryClientProvider>
);

describe('useMaterialList', () => {
  it('정렬·페이지·크기를 보내고, 페이지를 이어 붙여 준다', async () => {
    const requests: string[] = [];
    server.use(
      getListMaterialsMockHandler(({ request }) => {
        const params = new URL(request.url).searchParams;
        requests.push(params.toString());
        const page = Number(params.get('page'));
        return {
          content: [material(page * 2 + 1), material(page * 2 + 2)],
          page,
          size: 2,
          totalElements: 4,
          totalPages: 2,
        };
      }),
    );

    const { result } = renderHook(() => useMaterialList('TITLE'), { wrapper });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(result.current.data?.map((m) => m.materialId)).toEqual([1, 2]);
    expect(result.current.hasNextPage).toBe(true);

    await act(() => result.current.fetchNextPage());

    await waitFor(() =>
      expect(result.current.data?.map((m) => m.materialId)).toEqual([1, 2, 3, 4]),
    );
    expect(result.current.hasNextPage).toBe(false);
    expect(requests).toEqual([
      `sort=TITLE&page=0&size=${MATERIAL_PAGE_SIZE}`,
      `sort=TITLE&page=1&size=${MATERIAL_PAGE_SIZE}`,
    ]);
  });
});
