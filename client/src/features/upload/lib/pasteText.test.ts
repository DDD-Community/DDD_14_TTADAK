import { describe, expect, it } from 'vitest';

import {
  MAX_TEXT_LENGTH,
  MIN_TEXT_LENGTH,
  checkPasteText,
  defaultPasteName,
} from '@/features/upload/lib/pasteText';

describe('checkPasteText', () => {
  it('비었거나 공백뿐이면 empty다', () => {
    expect(checkPasteText('')).toBe('empty');
    expect(checkPasteText('  \n\t ')).toBe('empty');
  });

  it('29자는 짧고 30자부터 받는다', () => {
    expect(checkPasteText('가'.repeat(MIN_TEXT_LENGTH - 1))).toBe('short');
    expect(checkPasteText('가'.repeat(MIN_TEXT_LENGTH))).toBe('ok');
  });

  it('100,000자까지 받고 100,001자는 길다', () => {
    expect(checkPasteText('가'.repeat(MAX_TEXT_LENGTH))).toBe('ok');
    expect(checkPasteText('가'.repeat(MAX_TEXT_LENGTH + 1))).toBe('long');
  });

  it('줄바꿈은 글자 수에 넣지 않는다', () => {
    expect(checkPasteText(`${'가'.repeat(29)}\n`)).toBe('short');
  });
});

describe('defaultPasteName', () => {
  it('첫 줄을 쓴다', () => {
    expect(defaultPasteName('선사 시대의 생활\n구석기 시대 사람들은')).toBe('선사 시대의 생활');
  });

  it('앞쪽 빈 줄은 건너뛰고 앞뒤 공백을 지운다', () => {
    expect(defaultPasteName('\n  \r\n  고조선  \n8조법')).toBe('고조선');
  });

  it('30자를 넘으면 30자에서 자른다', () => {
    expect(defaultPasteName('가'.repeat(31))).toBe('가'.repeat(30));
  });

  it('글이 비면 빈 이름이다', () => {
    expect(defaultPasteName('   ')).toBe('');
  });
});
