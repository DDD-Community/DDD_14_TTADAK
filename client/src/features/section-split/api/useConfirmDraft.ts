import { useQueryClient } from '@tanstack/react-query';

import {
  getGetMaterialStatusQueryKey,
  getListMaterialsQueryKey,
} from '@/shared/api/generated/material/material';
import { useConfirmMaterial } from '@/shared/api/generated/section/section';

/**
 * [이대로 시작하기]로 초안을 확정한다(openapi `confirmMaterial`).
 * 확정하면 자료의 처리 상태와 내 자료 목록의 카드가 바뀌므로 둘 다 다시 부르게 한다.
 */
export const useConfirmDraft = (materialId: number) => {
  const queryClient = useQueryClient();
  return useConfirmMaterial({
    mutation: {
      onSuccess: () =>
        Promise.all([
          queryClient.invalidateQueries({ queryKey: getGetMaterialStatusQueryKey(materialId) }),
          queryClient.invalidateQueries({ queryKey: getListMaterialsQueryKey() }),
        ]),
    },
  });
};
