import { useGetSections } from '@/shared/api/generated/section/section';

/**
 * 확정한 자료의 회차 목록(GET /materials/{materialId}/sections).
 * 단계 상태는 필사하고 돌아오면 바뀌므로 화면에 들어올 때마다 새로 묻는다.
 */
export const useSectionsQuery = (materialId: number) =>
  useGetSections(materialId, { query: { staleTime: 0 } });
