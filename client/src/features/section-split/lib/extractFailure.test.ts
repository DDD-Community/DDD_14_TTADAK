import { describe, expect, it } from 'vitest';

import { extractFailureMessage } from '@/features/section-split/lib/extractFailure';

describe('extractFailureMessage', () => {
  it('글 뽑기 실패 이유마다 위키의 제목과 본문을 준다', () => {
    expect(extractFailureMessage('SCANNED_PDF')).toEqual({
      title: '스캔한 PDF는 아직 올릴 수 없어요',
      description: '글자로 된 PDF를 올려 주세요.',
    });
    expect(extractFailureMessage('ENCRYPTED_PDF').title).toBe('암호가 걸린 PDF예요');
    expect(extractFailureMessage('ENCODING_FAILED').title).toBe('글자가 깨져서 읽지 못했어요');
    expect(extractFailureMessage('TOO_SHORT').title).toBe('글이 너무 짧아요');
    expect(extractFailureMessage('TOO_LONG').title).toBe('글이 너무 길어요');
  });

  it('위키에 따로 없는 이유와 모르는 이유는 그 밖의 실패 문구다', () => {
    const other = { title: '글자를 읽지 못했어요', description: '파일을 다시 올려 주세요.' };
    expect(extractFailureMessage('EXTRACTION_FAILED')).toEqual(other);
    expect(extractFailureMessage('CONTENT_TOO_LARGE')).toEqual(other);
    expect(extractFailureMessage(null)).toEqual(other);
  });
});
