import { createFileRoute, notFound } from '@tanstack/react-router';

import { SectionSplitPage } from '@/pages/section-split/SectionSplitPage';

export const Route = createFileRoute('/materials/$materialId/split')({
  params: {
    parse: ({ materialId }) => {
      const id = Number(materialId);
      // 자료 id는 1 이상의 정수다. 그 밖의 주소는 없는 페이지로 본다.
      if (!Number.isSafeInteger(id) || id < 1) throw notFound();
      return { materialId: id };
    },
    stringify: ({ materialId }) => ({ materialId: String(materialId) }),
  },
  component: SectionSplitPage,
});
