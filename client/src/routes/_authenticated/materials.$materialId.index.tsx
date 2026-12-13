import { createFileRoute, notFound } from '@tanstack/react-router';

import { SectionListRoute } from '@/routes/-components/SectionListRoute';

/** 회차 목록(4.0). 내 자료의 카드 버튼과 회차 확정 뒤 이동으로 들어온다. */
export const Route = createFileRoute('/_authenticated/materials/$materialId/')({
  params: {
    // 숫자가 아닌 경로는 없는 화면(404)으로 본다.
    parse: ({ materialId }) => {
      if (!/^\d+$/.test(materialId)) throw notFound();
      return { materialId: Number(materialId) };
    },
    stringify: ({ materialId }) => ({ materialId: String(materialId) }),
  },
  component: SectionListRoute,
});
