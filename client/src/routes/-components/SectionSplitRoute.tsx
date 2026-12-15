import { getRouteApi } from '@tanstack/react-router';

import { SectionSplitPage } from '@/pages/section-split/SectionSplitPage';

const route = getRouteApi('/_authenticated/materials/$materialId/split');

/** 경로의 materialId를 화면에 넘긴다. */
export const SectionSplitRoute = () => {
  const { materialId } = route.useParams();
  return <SectionSplitPage materialId={materialId} />;
};
