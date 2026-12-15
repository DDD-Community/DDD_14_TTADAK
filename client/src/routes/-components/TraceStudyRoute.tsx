import { getRouteApi } from '@tanstack/react-router';

import { TraceStudyPage } from '@/pages/trace-study/TraceStudyPage';

const route = getRouteApi('/_authenticated/materials/$materialId/sections/$sectionId/trace');

/** 경로의 materialId·sectionId를 화면에 넘긴다. */
export const TraceStudyRoute = () => {
  const { materialId, sectionId } = route.useParams();
  return <TraceStudyPage materialId={materialId} sectionId={sectionId} />;
};
