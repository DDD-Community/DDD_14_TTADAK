import { createFileRoute, notFound } from '@tanstack/react-router';

import { SectionSplitRoute } from '@/routes/-components/SectionSplitRoute';

/** 회차 구분(3.1–3.3). 자료 업로드와 다시 나누기 뒤, 내 자료의 처리 중·실패 카드에서 들어온다. */
export const Route = createFileRoute('/_authenticated/materials/$materialId/split')({
  params: {
    // 숫자가 아닌 경로는 없는 화면(404)으로 본다.
    parse: ({ materialId }) => {
      if (!/^\d+$/.test(materialId)) throw notFound();
      return { materialId: Number(materialId) };
    },
    stringify: ({ materialId }) => ({ materialId: String(materialId) }),
  },
  component: SectionSplitRoute,
});
