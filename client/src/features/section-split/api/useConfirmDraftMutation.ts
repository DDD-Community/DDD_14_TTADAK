import { useQueryClient } from '@tanstack/react-query';

import { getGetMaterialStatusQueryKey } from '@/shared/api/generated/material/material';
import { useConfirmMaterial } from '@/shared/api/generated/section/section';

/**
 * 초안 확정(POST /materials/{materialId}/confirmation). 조정한 회차 목록 전체를 한 번에 보낸다(LOG-509).
 * 실패하면(이미 확정했거나 다시 나누는 중인 409 등) 처리 상태를 다시 물어 화면을 맞춘다.
 */
export const useConfirmDraftMutation = () => {
  const queryClient = useQueryClient();
  return useConfirmMaterial({
    mutation: {
      onError: (_error, { materialId }) => {
        void queryClient.invalidateQueries({ queryKey: getGetMaterialStatusQueryKey(materialId) });
      },
    },
  });
};
