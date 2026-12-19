import { describe, expect, it } from 'vitest';

import { initialConsonants, objectParticle } from '@/shared/lib/korean';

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

describe('initialConsonants', () => {
  it('한글 음절은 초성으로, 공백·부호·영문·숫자는 그대로 둔다', () => {
    expect(initialConsonants('부호화는 정보를 꼴로 바꾸는 일이다.')).toBe(
      'ㅂㅎㅎㄴ ㅈㅂㄹ ㄲㄹ ㅂㄲㄴ ㅇㅇㄷ.',
    );
    expect(initialConsonants('DNA 2개, 쌍')).toBe('DNA 2ㄱ, ㅆ');
  });

  it('풀어 쓴 자모(NFD)도 합쳐서 본다', () => {
    expect(initialConsonants('한'.normalize('NFD'))).toBe('ㅎ');
  });
});
