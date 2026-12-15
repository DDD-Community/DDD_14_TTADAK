import { describe, expect, it } from 'vitest';

import { isMatch, judge } from '@/features/transcription/model/trace/judge';

const TARGET = '광계 I 반응 중심 P700 700nm 빛을 가장 잘 흡수';

describe('judge', () => {
  it('칠 글은 32칸이다', () => {
    expect(TARGET).toHaveLength(32);
  });

  it('같은 자리 글자가 다르면 틀림이고, 치지 않은 칸은 칠 글 글자로 아직이다', () => {
    const cells = judge(TARGET, '광계 1', false);
    expect(cells).toHaveLength(32);
    expect(cells.slice(0, 3).map((c) => c.status)).toEqual(['ok', 'ok', 'ok']);
    expect(cells[3]).toEqual({ index: 3, char: '1', status: 'bad' });
    expect(cells.slice(4).every((c) => c.status === 'yet')).toBe(true);
    expect(cells[4].char).toBe(' ');
    expect(cells[5].char).toBe('반');
  });

  it('대소문자가 다르면 틀림이다', () => {
    expect(judge(TARGET, '광계 I 반응 중심 p700', false)[11].status).toBe('bad');
  });

  it('친 글의 칸 경계 글자는 지우지 않고 비교한다', () => {
    const cells = judge(TARGET, '광계 I 반응 중심 P700 /', false);
    expect(TARGET[16]).toBe('7');
    expect(cells[16].status).toBe('bad');
  });

  it('조합 중인 마지막 글자는 판정하지 않는다', () => {
    const cells = judge(TARGET, '광계 I 반응 중심 P700 700nm 빛을 가장 잘 흡ㅅ', true);
    expect(cells[31].status).toBe('comp');
  });

  it('칠 글보다 길게 친 글자는 넘침이고 친 글자를 보인다', () => {
    const cells = judge('빛', '빛을', false);
    expect(cells[1]).toEqual({ index: 1, char: '을', status: 'over' });
  });
});

describe('isMatch', () => {
  it('조합 중이어도 친 글이 칠 글과 같으면 일치다', () => {
    expect(isMatch(TARGET, '광계 I 반응 중심 P700 700nm 빛을 가장 잘 흡수')).toBe(true);
  });

  it('칠 글이 비어 있으면 일치가 아니다', () => {
    expect(isMatch('', '')).toBe(false);
  });
});
