import { describe, expect, it } from 'vitest';

import {
  MATERIAL_TITLE_MAX_LENGTH,
  validateMaterialTitle,
} from '@/features/material/model/material-title';

describe('validateMaterialTitle', () => {
  it('앞뒤 공백을 뺀 이름이 1–30자면 오류가 없다', () => {
    expect(validateMaterialTitle('  한국사  ')).toBeNull();
    expect(validateMaterialTitle('가'.repeat(MATERIAL_TITLE_MAX_LENGTH))).toBeNull();
  });

  it('비었거나 공백뿐이면 입력을 요청한다', () => {
    expect(validateMaterialTitle('')).toBe('이름을 입력해 주세요');
    expect(validateMaterialTitle('   ')).toBe('이름을 입력해 주세요');
  });

  it('30자를 넘으면 알린다', () => {
    expect(validateMaterialTitle('가'.repeat(MATERIAL_TITLE_MAX_LENGTH + 1))).toBe(
      '30자까지 쓸 수 있어요',
    );
  });
});
