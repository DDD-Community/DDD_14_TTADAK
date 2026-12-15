import { createFileRoute, notFound } from '@tanstack/react-router';

import { TraceStudyRoute } from '@/routes/-components/TraceStudyRoute';

type TraceSearch = { materialId?: number };

/** 따라 쓰기(4.2). 회차 목록·회차 카드에서 들어온다. */
export const Route = createFileRoute('/sections/$sectionId/trace')({
  // 끝난 뒤 "회차 목록으로"가 갈 자료. 판 응답에 자료 id가 없어 회차 목록에서 실어 보낸다.
  validateSearch: (search: Record<string, unknown>): TraceSearch => {
    const materialId = Number(search.materialId);
    return Number.isInteger(materialId) && materialId > 0 ? { materialId } : {};
  },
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
