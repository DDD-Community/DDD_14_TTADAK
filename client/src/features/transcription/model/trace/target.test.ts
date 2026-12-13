import { describe, expect, it } from 'vitest';

import {
  normalizeTyped,
  toTarget,
  toTargetSegments,
} from '@/features/transcription/model/trace/target';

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

describe('toTargetSegments', () => {
  it.each([
    '① 엽록체(葉綠體)에서 CO₂와 H₂O로 포도당을 만든다.',
    '광계 Ⅰ / 반응 중심 P700 / 700nm 빛을 가장 잘 흡수',
    '명반응 → 암반응 순서로 일어난다.',
    '빛·물·이산화 탄소가 쓰인다…',
    '光合成',
    '  앞뒤  공백  ',
    '“빛” 1–3주차 3～5 3×4 café ㎏',
  ])('조각의 칠 글을 이으면 칠 글과 같고 원문을 이으면 원문과 같다 %s', (text) => {
    const segments = toTargetSegments(text);
    // 한 조각으로 되돌아가는 대비책이 아니라 글자별 조각이어야 한다
    expect(segments.length).toBeGreaterThan(1);
    expect(segments.map((segment) => segment.target).join('')).toBe(toTarget(text));
    expect(segments.map((segment) => segment.text).join('')).toBe(text);
  });

  it('치지 않는 글자와 한자 괄호는 칸을 차지하지 않는다', () => {
    expect(toTargetSegments('① 빛(光)이')).toEqual([
      { text: '①', target: '' },
      { text: ' ', target: '' },
      { text: '빛', target: '빛' },
      { text: '(光)', target: '' },
      { text: '이', target: '이' },
    ]);
  });

  it('한 글자가 여러 칸이 되는 글자는 그 조각이 칸을 모두 가진다', () => {
    expect(toTargetSegments('끝…')).toEqual([
      { text: '끝', target: '끝' },
      { text: '…', target: '...' },
    ]);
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
