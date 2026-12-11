import type { MaterialStatus } from '@/shared/api/generated/model/materialStatus';

/** 처리 상태를 다시 물을 간격(API 계약: 2초마다). */
export const STATUS_POLL_INTERVAL_MS = 2000;
/** 이만큼 지나면 "보통 1~2분 걸려요"를 보여 준다(위키 session-split, 12/10 PM 결정). */
export const SLOW_NOTICE_MS = 10_000;
/** 이만큼 기다려도 끝나지 않으면 나누기 실패 화면으로 간다(SEC-07, 12/10 PM 결정). */
export const SPLIT_TIMEOUT_MS = 120_000;

/** 회차 하나의 목표 글자 수(SEC-16). 나누는 중 자리 카드 수를 어림하는 데 쓴다. */
const TARGET_SECTION_CHARS = 1200;
/** 글자 수를 모를 때의 자리 카드 수. Figma 3.1과 같다. */
const DEFAULT_SKELETONS = 3;
/** 자리 카드가 화면을 넘지 않게 둔 최대 수. */
const MAX_SKELETONS = 5;

/** 글 뽑기나 회차 나누기를 하는 중이면 처리 상태를 계속 묻는다. */
export const isProcessing = (status: MaterialStatus | undefined) =>
  status === undefined || status === 'EXTRACTING' || status === 'SPLITTING';

/** 나누는 중 화면의 자리 카드 수. 전체 글자 수를 목표 분량으로 나눠 어림한다. */
export const skeletonCount = (charCount: number | undefined) => {
  if (charCount === undefined || charCount <= 0) return DEFAULT_SKELETONS;
  return Math.min(Math.max(Math.ceil(charCount / TARGET_SECTION_CHARS), 1), MAX_SKELETONS);
};
