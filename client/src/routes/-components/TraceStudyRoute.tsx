import { getRouteApi } from '@tanstack/react-router';

import { TraceStudyPage } from '@/pages/trace-study/TraceStudyPage';

const route = getRouteApi('/sections/$sectionId/trace');

/** 경로의 sectionId와 검색 파라미터의 materialId를 화면에 넘긴다. */
export const TraceStudyRoute = () => {
  const { sectionId } = route.useParams();
  const { materialId } = route.useSearch();
  return <TraceStudyPage sectionId={sectionId} materialId={materialId} />;
};
