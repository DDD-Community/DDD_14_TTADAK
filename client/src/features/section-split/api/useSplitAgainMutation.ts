import { useCreateSplit } from '@/shared/api/generated/section/section';

/**
 * 다시 나누기(POST /materials/{materialId}/splits). 실패 화면의 다시 나누기는 AUTO, 나누지 않고 시작은 NONE,
 * 회차 확인의 전체 다시 나누기는 AUTO를 보낸다. 202 뒤에는 처리 상태를 다시 2초마다 묻는다.
 */
export const useSplitAgainMutation = () => useCreateSplit();
