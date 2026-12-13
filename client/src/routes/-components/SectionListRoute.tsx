import { getRouteApi } from '@tanstack/react-router';

import { SectionListPage } from '@/pages/section-list/SectionListPage';

const route = getRouteApi('/_authenticated/materials/$materialId/');

/** 경로의 materialId를 화면에 넘긴다. */
export const SectionListRoute = () => {
  const { materialId } = route.useParams();
  return <SectionListPage materialId={materialId} />;
};
