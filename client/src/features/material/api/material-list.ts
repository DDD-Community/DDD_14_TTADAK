import { keepPreviousData, useInfiniteQuery } from '@tanstack/react-query';

import { getListMaterialsQueryKey, listMaterials } from '@/shared/api/generated/material/material';
import type { MaterialSort } from '@/shared/api/generated/model';
import { getNextPage } from '@/shared/api/pagination';

/** 한 번에 받는 자료 수. 서버 기본값과 같다. */
export const MATERIAL_PAGE_SIZE = 20;

/**
 * 내 자료 무한 목록의 query key. 생성 key 뒤에 'infinite'를 붙인다.
 * 일반 목록 쿼리와 캐시 모양(InfiniteData)이 달라 key를 나누고,
 * 앞부분이 같아 `getListMaterialsQueryKey()`로 함께 무효화된다.
 */
export const getMaterialListInfiniteQueryKey = (sort: MaterialSort) =>
  [...getListMaterialsQueryKey({ sort }), 'infinite'] as const;

/**
 * 내 자료 목록. 페이지를 이어 붙인 `MaterialSummary[]`를 data로 준다.
 * 정렬을 바꾸는 동안에는 이전 목록을 보여 준다(화면이 로딩으로 깜빡이지 않게).
 */
export const useMaterialList = (sort: MaterialSort) =>
  useInfiniteQuery({
    queryKey: getMaterialListInfiniteQueryKey(sort),
    queryFn: ({ pageParam, signal }) =>
      listMaterials({ sort, page: pageParam, size: MATERIAL_PAGE_SIZE }, undefined, signal),
    initialPageParam: 0,
    getNextPageParam: getNextPage,
    placeholderData: keepPreviousData,
    select: (data) => data.pages.flatMap((page) => page.content ?? []),
  });
