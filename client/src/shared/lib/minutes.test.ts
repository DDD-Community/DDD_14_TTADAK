import { describe, expect, it } from 'vitest';

import { formatMinutes } from '@/shared/lib/minutes';

describe('formatMinutes', () => {
  it('"약 n분", 1시간부터는 시간과 분으로 쓴다', () => {
    expect(formatMinutes(5)).toBe('약 5분');
    expect(formatMinutes(60)).toBe('약 1시간');
    expect(formatMinutes(90)).toBe('약 1시간 30분');
  });
});
