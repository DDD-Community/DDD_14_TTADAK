import { useQueryClient } from '@tanstack/react-query';

import { getListMaterialsQueryKey } from '@/shared/api/generated/material/material';
import { useCreateSplit } from '@/shared/api/generated/section/section';

/**
 * 3.3에서 [다시 나누기]·[나누지 않고 시작]으로 회차 나누기를 다시 요청한다(openapi `createSplit`).
 * 자료가 실패에서 처리 중으로 바뀌므로 내 자료 목록을 다시 부르게 한다.
 * 이 화면의 상태 폴링은 호출한 쪽이 `restart`로 다시 시작한다.
 */
export const useResplit = () => {
  const queryClient = useQueryClient();
  return useCreateSplit({
    mutation: {
      onSuccess: () => queryClient.invalidateQueries({ queryKey: getListMaterialsQueryKey() }),
    },
  });
};
