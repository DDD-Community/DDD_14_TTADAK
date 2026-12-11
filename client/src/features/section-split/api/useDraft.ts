import { useQuery } from '@tanstack/react-query';

import { getGetDraftQueryOptions } from '@/shared/api/generated/section/section';

/**
 * 회차 초안을 한 번 불러온다. 처리 상태가 DRAFT일 때만 부른다(openapi `getDraft`).
 * 조정하는 동안 서버를 부르지 않으므로 창에 돌아와도 다시 부르지 않는다.
 */
export const useDraft = (materialId: number, enabled: boolean) =>
  useQuery(
    getGetDraftQueryOptions(materialId, {
      query: {
        enabled,
        // 들어올 때마다 서버의 초안으로 시작한다. 다시 나누기 뒤의 새 초안을 놓치지 않게 한다.
        staleTime: 0,
        refetchOnWindowFocus: false,
      },
    }),
  );
