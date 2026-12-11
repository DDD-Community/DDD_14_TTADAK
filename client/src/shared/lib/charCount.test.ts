import { describe, expect, it } from 'vitest';

import { countChars, formatCharCount } from '@/shared/lib/charCount';

describe('countChars', () => {
  it('공백은 세고 줄바꿈은 세지 않는다', () => {
    expect(countChars('가 나\n다\r\n라')).toBe(5);
  });

  it('NFD로 풀어 쓴 한글도 NFC로 합쳐 한 글자로 센다', () => {
    expect(countChars('한글'.normalize('NFD'))).toBe(2);
  });

  it('이모지처럼 두 단위로 된 문자도 한 글자로 센다', () => {
    expect(countChars('😀a')).toBe(2);
  });
});

describe('formatCharCount', () => {
  it('세 자리마다 쉼표를 찍고 자를 붙인다', () => {
    expect(formatCharCount(18240)).toBe('18,240자');
    expect(formatCharCount(0)).toBe('0자');
  });
});
