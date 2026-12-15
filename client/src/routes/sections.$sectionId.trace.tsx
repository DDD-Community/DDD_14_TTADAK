import { createFileRoute, notFound } from '@tanstack/react-router';

import { TraceStudyRoute } from '@/routes/-components/TraceStudyRoute';

/** 따라 쓰기(4.2). 회차 목록·회차 카드에서 들어온다. */
export const Route = createFileRoute('/sections/$sectionId/trace')({
  params: {
    // 숫자가 아닌 경로는 없는 화면(404)으로 본다.
    parse: ({ sectionId }) => {
      if (!/^\d+$/.test(sectionId)) throw notFound();
      return { sectionId: Number(sectionId) };
    },
    stringify: ({ sectionId }) => ({ sectionId: String(sectionId) }),
  },
  component: TraceStudyRoute,
});
