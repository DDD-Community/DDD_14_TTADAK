import { useGetDraft } from '@/shared/api/generated/section/section';

/**
 * 회차 초안(GET /materials/{materialId}/draft). 처리 상태가 초안(DRAFT)일 때만 묻는다.
 * 화면에 들어올 때마다 새로 묻지만, 창을 다시 보거나 연결이 돌아왔을 때는 묻지 않는다.
 * 새 초안이 오면 화면이 고친 목록을 버리고 새로 그리기 때문이다.
 */
export const useDraftQuery = (materialId: number, enabled: boolean) =>
  useGetDraft(materialId, {
    query: { enabled, staleTime: 0, refetchOnWindowFocus: false, refetchOnReconnect: false },
  });
