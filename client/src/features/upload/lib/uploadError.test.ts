import { describe, expect, it } from 'vitest';

import { uploadErrorMessage } from '@/features/upload/lib/uploadError';
import { ApiRequestError } from '@/shared/api/error';

const apiError = (code: string, status = 400) =>
  new ApiRequestError({ status, code, message: '서버 문구' });

describe('uploadErrorMessage', () => {
  it('서버 code에 맞는 위키 문구를 쓴다', () => {
    expect(uploadErrorMessage(apiError('MATERIAL_TEXT_TOO_SHORT'))).toBe(
      '글이 너무 짧아요. 30자 이상인 자료를 올려 주세요.',
    );
  });

  it('연결이 끊기면 연결을 확인하라고 쓴다', () => {
    expect(uploadErrorMessage(apiError('NETWORK_ERROR', 0))).toBe(
      '인터넷 연결을 확인하고 다시 시도해 주세요.',
    );
  });

  it('모르는 실패는 다시 시도하라고 쓴다', () => {
    expect(uploadErrorMessage(apiError('DEFAULT_VALIDATION_FAILED'))).toBe(
      '자료를 올리지 못했어요. 다시 시도해 주세요.',
    );
    expect(uploadErrorMessage(new Error('x'))).toBe('자료를 올리지 못했어요. 다시 시도해 주세요.');
  });
});
