import { useConfirmMaterial } from '@/shared/api/generated/section/section';

/** 초안 확정(POST /materials/{materialId}/confirmation). 조정한 회차 목록 전체를 한 번에 보낸다(LOG-509). */
export const useConfirmDraftMutation = () => useConfirmMaterial();
