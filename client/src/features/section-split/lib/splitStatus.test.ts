import { describe, expect, it } from 'vitest';

import { isProcessing } from '@/features/section-split/lib/splitStatus';

describe('isProcessing', () => {
  it('아직 모르거나 글 뽑기·나누기·원문 정리 중이면 계속 묻는다', () => {
    expect(isProcessing(undefined)).toBe(true);
    expect(isProcessing('EXTRACTING')).toBe(true);
    expect(isProcessing('SPLITTING')).toBe(true);
    expect(isProcessing('REFINING')).toBe(true);
  });

  it('초안·실패·확정이면 멈춘다', () => {
    expect(isProcessing('DRAFT')).toBe(false);
    expect(isProcessing('FAILED')).toBe(false);
    expect(isProcessing('CONFIRMED')).toBe(false);
  });
});
