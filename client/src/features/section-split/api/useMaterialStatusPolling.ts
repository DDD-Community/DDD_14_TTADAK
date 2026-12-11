import { useGetMaterialStatus } from '@/shared/api/generated/material/material';
import { isProcessing, STATUS_POLL_INTERVAL_MS } from '@/features/section-split/lib/splitStatus';

/**
 * 자료 처리 상태(GET /materials/{materialId}/status). 글 뽑기·나누기 중이면 2초마다 다시 묻고,
 * 초안·실패·확정이 되면 멈춘다. 화면에 다시 들어오면 늘 새로 묻는다.
 */
export const useMaterialStatusPolling = (materialId: number) =>
  useGetMaterialStatus(materialId, {
    query: {
      staleTime: 0,
      refetchInterval: (query) =>
        isProcessing(query.state.data?.status) && query.state.status !== 'error'
          ? STATUS_POLL_INTERVAL_MS
          : false,
    },
  });
