import { createFileRoute, notFound } from '@tanstack/react-router';

import { SectionListRoute } from '@/routes/-components/SectionListRoute';

/** 회차 목록(4.0). 아직 다른 화면과 잇지 않아 주소를 직접 열어서만 들어온다. */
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
