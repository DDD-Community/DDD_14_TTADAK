import { useQueryClient } from '@tanstack/react-query';

import { getGetMaterialStatusQueryKey } from '@/shared/api/generated/material/material';
import { getGetDraftQueryKey, useCreateSplit } from '@/shared/api/generated/section/section';

/**
 * 다시 나누기(POST /materials/{materialId}/splits). 실패 화면의 다시 나누기는 AUTO, 나누지 않고 시작은 NONE,
 * 회차 확인의 전체 다시 나누기는 AUTO를 보낸다. 202 뒤에는 서버가 나누는 중이라, 바로 나누는 중으로 바꾸고
 * 처리 상태를 다시 2초마다 묻는다. 앞 초안은 지워 두어, 새 초안을 받기 전에 앞 목록이 잠깐 보이지 않게 한다.
 */
export const useSplitAgainMutation = () => {
  const queryClient = useQueryClient();
  return useCreateSplit({
    mutation: {
      onSuccess: (_data, { materialId }) => {
        const statusKey = getGetMaterialStatusQueryKey(materialId);
        queryClient.setQueryData(statusKey, (old) =>
          old ? { ...old, status: 'SPLITTING' as const } : old,
        );
        queryClient.removeQueries({ queryKey: getGetDraftQueryKey(materialId) });
        void queryClient.invalidateQueries({ queryKey: statusKey });
      },
    },
  });
};
