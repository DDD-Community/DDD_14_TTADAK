import { useQueryClient } from '@tanstack/react-query';

import {
  getListMaterialsQueryKey,
  useDeleteMaterial,
  useUpdateMaterial,
} from '@/shared/api/generated/material/material';

/** 앞부분이 같은 모든 목록 쿼리(무한 목록 포함)를 무효화한다. 다시 받을 때까지 기다린다. */
const useInvalidateMaterialList = () => {
  const queryClient = useQueryClient();
  return () => queryClient.invalidateQueries({ queryKey: getListMaterialsQueryKey() });
};

/** 자료 이름 바꾸기. 성공하면 목록을 다시 받는다. */
export const useRenameMaterial = () => {
  const invalidate = useInvalidateMaterialList();
  return useUpdateMaterial({ mutation: { onSuccess: invalidate } });
};

/** 자료 삭제. 성공하면 목록을 다시 받는다. */
export const useRemoveMaterial = () => {
  const invalidate = useInvalidateMaterialList();
  return useDeleteMaterial({ mutation: { onSuccess: invalidate } });
};
