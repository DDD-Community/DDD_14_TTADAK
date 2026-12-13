import { keepPreviousData, useInfiniteQuery } from '@tanstack/react-query';
import { useEffect } from 'react';

import { getListMaterialsQueryKey, listMaterials } from '@/shared/api/generated/material/material';
import { MaterialSort } from '@/shared/api/generated/model';
import { getNextPage } from '@/shared/api/pagination';

import { pickLastStudiedMaterialId } from '@/features/material/model/material-card';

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
    initialPageParam: 1,
    getNextPageParam: getNextPage,
    placeholderData: keepPreviousData,
    select: (data) => data.pages.flatMap((page) => page.content ?? []),
  });

/** 학습 기록을 찾으며 더 받는 한도. 필사한 적이 없으면 모든 페이지를 받게 되는 것을 막는다. */
const LAST_STUDIED_SEARCH_LIMIT = MATERIAL_PAGE_SIZE * 3;

/**
 * 가장 최근에 학습한 자료의 id. 화면의 정렬과 상관없이 최근 학습 순 목록에서 찾는다.
 * 서버는 필사한 적 없는 자료를 넣은 시각으로 견줘 섞어 주므로, 받은 페이지에 학습 기록이 없으면 다음 페이지를 더 받는다.
 */
export const useLastStudiedMaterialId = () => {
  const { data, hasNextPage, isFetching, isFetchNextPageError, fetchNextPage } = useMaterialList(
    MaterialSort.RECENTLY_STUDIED,
  );
  const materialId = pickLastStudiedMaterialId(data ?? []);
  const loadedCount = data?.length ?? 0;
  const shouldSearch =
    materialId === null && hasNextPage && loadedCount < LAST_STUDIED_SEARCH_LIMIT;

  // loadedCount가 의존값에 있어야, 받는 중 상태가 렌더되기 전에 응답이 와도 이어서 받는다.
  useEffect(() => {
    if (!shouldSearch || isFetching || isFetchNextPageError || loadedCount === 0) return;
    // 목록이 같은 쿼리를 받고 있으면 끊지 않는다.
    void fetchNextPage({ cancelRefetch: false });
  }, [shouldSearch, loadedCount, isFetching, isFetchNextPageError, fetchNextPage]);

  return materialId;
};
