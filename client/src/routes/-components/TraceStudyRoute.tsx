import { getRouteApi } from '@tanstack/react-router';

import { TraceStudyPage } from '@/pages/trace-study/TraceStudyPage';

const route = getRouteApi('/sections/$sectionId/trace');

/** 경로의 sectionId를 화면에 넘긴다. */
export const TraceStudyRoute = () => {
  const { sectionId } = route.useParams();
  return <TraceStudyPage sectionId={sectionId} />;
};
