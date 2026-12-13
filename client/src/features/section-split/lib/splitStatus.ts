import type { MaterialStatus } from '@/shared/api/generated/model/materialStatus';

/** 처리 상태를 다시 물을 간격(API 계약: 2초마다). */
export const STATUS_POLL_INTERVAL_MS = 2000;
/** 이만큼 지나면 "보통 1~2분 걸려요"를 보여 준다(위키 session-split, 12/10 PM 결정). */
export const SLOW_NOTICE_MS = 10_000;
/** 이만큼 기다려도 끝나지 않으면 나누기 실패 화면으로 간다(SEC-07, 12/10 PM 결정). */
export const SPLIT_TIMEOUT_MS = 120_000;

/** 나누는 중 자리 카드 수. Figma 3.1처럼 나누는 중 카드 하나와 빈 카드 둘이다. */
export const SKELETON_COUNT = 3;

/**
 * 글 뽑기나 회차 나누기를 하는 중이면 처리 상태를 계속 묻는다.
 * 나누지 않고 시작(NONE)은 SPLITTING 대신 REFINING을 거친다(API 계약: 둘 다 "회차 나누는 중").
 */
export const isProcessing = (status: MaterialStatus | undefined) =>
  status === undefined ||
  status === 'EXTRACTING' ||
  status === 'SPLITTING' ||
  status === 'REFINING';
