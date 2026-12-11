import type { GetMaterialStatus200, MaterialStatus } from '@/shared/api/generated/model';

/**
 * 회차 나누기 경로가 보여 줄 화면.
 * in-progress 3.1 · draft 3.2 · split-failed 3.3 · extract-failed 글 뽑기 실패 · confirmed 확정한 자료
 */
export type SplitPhase = 'in-progress' | 'draft' | 'split-failed' | 'extract-failed' | 'confirmed';

const IN_PROGRESS: readonly MaterialStatus[] = ['EXTRACTING', 'SPLITTING', 'REFINING'];

/** 서버가 아직 처리하는 중이라 상태를 다시 물어야 하는지. */
export const isInProgress = (status: MaterialStatus | undefined) =>
  status !== undefined && IN_PROGRESS.includes(status);

/** 처리 상태 조회 응답으로 화면을 정한다(openapi `getMaterialStatus` 설명). */
export const toSplitPhase = ({ status, failureReason }: GetMaterialStatus200): SplitPhase => {
  switch (status) {
    case 'DRAFT':
      return 'draft';
    case 'CONFIRMED':
      return 'confirmed';
    case 'FAILED':
      // 원문이 있어 다시 나눌 수 있는 실패만 3.3이다. 그 밖은 글 뽑기 실패라 새로 올려야 한다.
      return failureReason === 'SPLIT_FAILED' ? 'split-failed' : 'extract-failed';
    default:
      return 'in-progress';
  }
};
