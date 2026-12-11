import { describe, expect, it } from 'vitest';

import { objectParticle } from '@/shared/lib/korean';

describe('objectParticle', () => {
  it('받침이 있으면 을, 없으면 를', () => {
    expect(objectParticle('갑오개혁')).toBe('을');
    expect(objectParticle('고려시대')).toBe('를');
    expect(objectParticle('3회차 · 근대사 ')).toBe('를');
  });

  it('한글이 아니면 를', () => {
    expect(objectParticle('ATP')).toBe('를');
    expect(objectParticle('')).toBe('를');
  });
});
