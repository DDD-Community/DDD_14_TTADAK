import { describe, expect, it } from 'vitest';

import { normalizeTyped, toTarget } from '@/features/transcription/model/trace/target';

describe('toTarget', () => {
  it.each([
    [
      '① 엽록체(葉綠體)에서 CO₂와 H₂O로 포도당을 만든다.',
      '엽록체에서 CO2와 H2O로 포도당을 만든다.',
    ],
    [
      '광계 Ⅰ / 반응 중심 P700 / 700nm 빛을 가장 잘 흡수',
      '광계 I 반응 중심 P700 700nm 빛을 가장 잘 흡수',
    ],
    ['명반응 → 암반응 순서로 일어난다.', '명반응 암반응 순서로 일어난다.'],
    ['빛·물·이산화 탄소가 쓰인다…', '빛물이산화 탄소가 쓰인다...'],
    ['光合成', ''],
  ])('원문을 칠 글로 바꾼다 %s', (text, target) => {
    expect(toTarget(text)).toBe(target);
  });

  it('키보드 글자로 바꿔 치는 글자를 바꾼다', () => {
    expect(toTarget('“빛” 1–3주차 3～5 3×4 café ㎏')).toBe('"빛" 1-3주차 3~5 3x4 cafe kg');
  });

  it('이모지는 칸을 남기지 않고 지운다', () => {
    expect(toTarget('빛😀을')).toBe('빛을');
  });
});

describe('normalizeTyped', () => {
  it('맨 앞 공백을 지우고 겹친 공백을 하나로 줄이며 칸 경계 글자는 남긴다', () => {
    expect(normalizeTyped(' 광계  I /')).toBe('광계 I /');
  });

  it('끝 공백은 남긴다', () => {
    expect(normalizeTyped('빛 ')).toBe('빛 ');
  });

  it('모바일 키보드가 바꿔 넣은 따옴표와 줄임표를 원래 글자로 되돌린다', () => {
    expect(normalizeTyped('“빛”…')).toBe('"빛"...');
  });

  it('친 글의 이모지를 지운다', () => {
    expect(normalizeTyped('빛😀')).toBe('빛');
  });
});
