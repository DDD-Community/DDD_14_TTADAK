import { createFileRoute, notFound } from '@tanstack/react-router';

import { TraceStudyRoute } from '@/routes/-components/TraceStudyRoute';

const isId = (value: string) => /^\d+$/.test(value);

/** 따라 쓰기(4.2). 회차 목록의 회차 카드에서 들어온다. 끝난 뒤 "회차 목록으로"는 주소의 자료로 돌아간다. */
export const Route = createFileRoute(
  '/_authenticated/materials/$materialId/sections/$sectionId/trace',
)({
  params: {
    // 숫자가 아닌 경로는 없는 화면(404)으로 본다.
    parse: ({ materialId, sectionId }) => {
      if (!isId(materialId) || !isId(sectionId)) throw notFound();
      return { materialId: Number(materialId), sectionId: Number(sectionId) };
    },
    stringify: ({ materialId, sectionId }) => ({
      materialId: String(materialId),
      sectionId: String(sectionId),
    }),
  },
  component: TraceStudyRoute,
});
