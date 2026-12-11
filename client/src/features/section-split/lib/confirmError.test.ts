import { describe, expect, it } from 'vitest';

import { confirmErrorMessage } from '@/features/section-split/lib/confirmError';
import { API_ERROR_CODE, ApiRequestError } from '@/shared/api/error';

const error = (status: number, code: string, fields: string[] = []) =>
  new ApiRequestError({
    status,
    code,
    message: 'x',
    fieldErrors: fields.map((field) => ({ field, reason: 'x' })),
  });

describe('confirmErrorMessage', () => {
  it('걸린 회차 번호를 1부터 세어 알린다', () => {
    expect(
      confirmErrorMessage(
        error(400, 'DEFAULT_VALIDATION_FAILED', [
          'sections[2].content',
          'sections[0].title',
          'sections[2].title',
        ]),
      ),
    ).toBe('1회차, 3회차를 확정할 수 없어요. 분량과 제목을 확인해 주세요.');
  });

  it('확정 전 상태가 아니면 그렇다고 알린다', () => {
    expect(confirmErrorMessage(error(409, 'MATERIAL_NOT_DRAFT'))).toBe(
      '이미 확정했거나 다시 나누는 중인 자료예요.',
    );
  });

  it('연결이 끊기면 연결을 확인하게 한다', () => {
    expect(confirmErrorMessage(error(0, API_ERROR_CODE.NETWORK))).toBe(
      '인터넷 연결을 확인하고 다시 시도해 주세요.',
    );
  });

  it('회차를 모르는 실패는 다시 시도하게 한다', () => {
    expect(confirmErrorMessage(error(400, 'DEFAULT_VALIDATION_FAILED', ['sections']))).toBe(
      '회차를 확정하지 못했어요. 다시 시도해 주세요.',
    );
    expect(confirmErrorMessage(new Error('x'))).toBe(
      '회차를 확정하지 못했어요. 다시 시도해 주세요.',
    );
  });
});
