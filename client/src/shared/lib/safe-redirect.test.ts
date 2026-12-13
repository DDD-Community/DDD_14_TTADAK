import { describe, expect, it } from 'vitest';

import { toSafeRedirect } from '@/shared/lib/safe-redirect';

describe('toSafeRedirect', () => {
  it('앱 안의 경로는 search와 hash까지 그대로 돌려준다', () => {
    expect(toSafeRedirect('/')).toBe('/');
    expect(toSafeRedirect('/materials/1?tab=memo#top')).toBe('/materials/1?tab=memo#top');
  });

  it('다른 출처로 나가는 값은 버린다', () => {
    expect(toSafeRedirect('https://evil.example')).toBeUndefined();
    expect(toSafeRedirect('//evil.example')).toBeUndefined();
    expect(toSafeRedirect('/\\evil.example')).toBeUndefined();
    expect(toSafeRedirect('javascript:alert(1)')).toBeUndefined();
    // 브라우저는 URL의 탭·줄바꿈을 지우므로 `/\t/host`는 `//host`가 된다.
    expect(toSafeRedirect('/\t/evil.example')).toBeUndefined();
    expect(toSafeRedirect('/\n/evil.example')).toBeUndefined();
  });

  it('/로 시작하지 않거나 문자열이 아니면 버린다', () => {
    expect(toSafeRedirect('materials')).toBeUndefined();
    expect(toSafeRedirect('')).toBeUndefined();
    expect(toSafeRedirect(undefined)).toBeUndefined();
    expect(toSafeRedirect(123)).toBeUndefined();
  });
});
