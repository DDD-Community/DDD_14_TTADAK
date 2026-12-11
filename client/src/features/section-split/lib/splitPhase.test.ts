import { describe, expect, it } from 'vitest';

import { isInProgress, toSplitPhase } from '@/features/section-split/lib/splitPhase';

describe('toSplitPhase', () => {
  it('글 뽑기·나누기·정제 중이면 진행 중이다', () => {
    expect(toSplitPhase({ status: 'EXTRACTING' })).toBe('in-progress');
    expect(toSplitPhase({ status: 'SPLITTING' })).toBe('in-progress');
    expect(toSplitPhase({ status: 'REFINING' })).toBe('in-progress');
  });

  it('DRAFT이면 초안이다. 다시 나누기가 실패해 앞의 초안이 남아도 초안이다', () => {
    expect(toSplitPhase({ status: 'DRAFT', isSplitSucceeded: true })).toBe('draft');
    expect(toSplitPhase({ status: 'DRAFT', isSplitSucceeded: false })).toBe('draft');
  });

  it('나누기 실패(SPLIT_FAILED)만 나누기 실패다', () => {
    expect(toSplitPhase({ status: 'FAILED', failureReason: 'SPLIT_FAILED' })).toBe('split-failed');
  });

  it('글 뽑기 실패는 나누기 실패와 다르다', () => {
    expect(toSplitPhase({ status: 'FAILED', failureReason: 'SCANNED_PDF' })).toBe('extract-failed');
    expect(toSplitPhase({ status: 'FAILED', failureReason: null })).toBe('extract-failed');
  });

  it('확정한 자료는 확정이다', () => {
    expect(toSplitPhase({ status: 'CONFIRMED' })).toBe('confirmed');
  });

  it('상태가 없으면 진행 중으로 본다', () => {
    expect(toSplitPhase({})).toBe('in-progress');
  });
});

describe('isInProgress', () => {
  it('진행 중인 상태에서만 참이다', () => {
    expect(isInProgress('SPLITTING')).toBe(true);
    expect(isInProgress('DRAFT')).toBe(false);
    expect(isInProgress(undefined)).toBe(false);
  });
});
