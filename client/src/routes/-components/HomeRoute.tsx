import { getRouteApi } from '@tanstack/react-router';

import { DEFAULT_MATERIAL_SORT } from '@/features/material';
import { HomePage } from '@/pages/home/HomePage';

const route = getRouteApi('/_authenticated/home');

/** `/home`의 검색 파라미터(?sort=)를 HomePage에 넘긴다. 기본 정렬이면 URL에서 뺀다. */
export const HomeRoute = () => {
  const { sort = DEFAULT_MATERIAL_SORT } = route.useSearch();
  const navigate = route.useNavigate();

  return (
    <HomePage
      sort={sort}
      onSortChange={(next) =>
        navigate({ search: next === DEFAULT_MATERIAL_SORT ? {} : { sort: next }, replace: true })
      }
    />
  );
};
