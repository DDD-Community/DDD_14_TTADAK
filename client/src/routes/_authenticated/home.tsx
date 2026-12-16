import { createFileRoute } from '@tanstack/react-router';

import { DEFAULT_MATERIAL_SORT, parseMaterialSort } from '@/features/material';
import type { MaterialSort } from '@/shared/api/generated/model';

import { HomeRoute } from '@/routes/-components/HomeRoute';

type HomeSearch = { sort?: MaterialSort };

export const Route = createFileRoute('/_authenticated/home')({
  // 모르는 정렬 값은 기본값으로 바꾸고, 기본값은 URL에 남기지 않는다.
  validateSearch: (search: Record<string, unknown>): HomeSearch => {
    const sort = parseMaterialSort(search.sort);
    return sort === DEFAULT_MATERIAL_SORT ? {} : { sort };
  },
  component: HomeRoute,
});
