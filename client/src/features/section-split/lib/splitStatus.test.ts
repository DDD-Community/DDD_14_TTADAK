import { describe, expect, it } from 'vitest';

import { isProcessing, skeletonCount } from '@/features/section-split/lib/splitStatus';

describe('isProcessing', () => {
  it('아직 모르거나 글 뽑기·나누기 중이면 계속 묻는다', () => {
    expect(isProcessing(undefined)).toBe(true);
    expect(isProcessing('EXTRACTING')).toBe(true);
    expect(isProcessing('SPLITTING')).toBe(true);
  });

  it('초안·실패·확정이면 멈춘다', () => {
    expect(isProcessing('DRAFT')).toBe(false);
    expect(isProcessing('FAILED')).toBe(false);
    expect(isProcessing('CONFIRMED')).toBe(false);
  });
});

describe('skeletonCount', () => {
  it('글자 수를 모르면 3개다', () => {
    expect(skeletonCount(undefined)).toBe(3);
    expect(skeletonCount(0)).toBe(3);
  });

  it('1,200자마다 하나씩 어림하고 1개에서 5개 사이로 둔다', () => {
    expect(skeletonCount(30)).toBe(1);
    expect(skeletonCount(1200)).toBe(1);
    expect(skeletonCount(1201)).toBe(2);
    expect(skeletonCount(3600)).toBe(3);
    expect(skeletonCount(100_000)).toBe(5);
  });
});
