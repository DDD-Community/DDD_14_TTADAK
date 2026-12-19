import { describe, expect, it } from 'vitest';

import { extractFailureError } from '@/features/upload/lib/extractFailure';

describe('extractFailureError', () => {
  it.each([
    ['SCANNED_PDF', 'scanned'],
    ['ENCRYPTED_PDF', 'encrypted'],
    ['TOO_SHORT', 'short'],
    ['TOO_LONG', 'long'],
    ['CONTENT_TOO_LARGE', 'long'],
    ['ENCODING_FAILED', 'unreadable'],
    ['EXTRACTION_FAILED', 'unreadable'],
  ] as const)('글 뽑기 실패 %s는 자료 넣기 오류 %s다', (reason, kind) => {
    expect(extractFailureError(reason)).toEqual({ kind });
  });

  it('회차 나누기 실패나 이유가 없으면 자료 넣기 오류가 아니다', () => {
    expect(extractFailureError('SPLIT_FAILED')).toBeUndefined();
    expect(extractFailureError(null)).toBeUndefined();
    expect(extractFailureError(undefined)).toBeUndefined();
  });
});
