/** 문장 하나의 정확도 조각. 계산 기준이 바뀌어도 같은 조각에서 센다(#195). */
export type SentenceAccuracy = {
  /** 판정이 난 칸 수: 칠 글 안의 칸 중 조합 중이 아닌 칸 */
  judged: number;
  /** 처음 판정이 맞음인 칸 수(LOG-710) */
  firstCorrect: number;
  /** 지금 맞음인 칸 수. 마친 문장이면 칠 글 칸 수와 같다 */
  currentCorrect: number;
};

export type AccuracyBasis = 'first' | 'current';

/** 여러 문장의 조각을 합쳐 정수 %로 내림한다. 판정이 난 칸이 없으면 `null`이다. */
export function combineAccuracy(parts: SentenceAccuracy[], basis: AccuracyBasis): number | null {
  let judged = 0;
  let correct = 0;
  for (const part of parts) {
    judged += part.judged;
    correct += basis === 'first' ? part.firstCorrect : part.currentCorrect;
  }
  if (judged === 0) return null;
  // 나눈 뒤 100을 곱하면 29/32*100 같은 값에서 부동소수 오차로 1이 덜 나올 수 있다
  return Math.floor((correct * 100) / judged);
}
