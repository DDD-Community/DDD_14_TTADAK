import { describe, expect, it } from 'vitest';

import { blankCells } from '@/features/transcription/model/blank/blankCells';
import { toTarget } from '@/features/transcription/model/trace/target';

const answerCells = (text: string, blanks: { start: number; end: number }[]) =>
  blankCells(text, blanks).map(({ start, end }) => toTarget(text).slice(start, end));

describe('blankCells', () => {
  it('원문 자리를 칠 글 칸 자리로 바꾼다', () => {
    const text = '기억은 부호화, 저장, 인출의 세 단계를 거친다.';
    const blanks = [
      { start: 4, end: 7 },
      { start: 9, end: 11 },
      { start: 13, end: 15 },
    ];
    expect(blankCells(text, blanks)).toEqual([
      { start: 4, end: 7 },
      { start: 9, end: 11 },
      { start: 13, end: 15 },
    ]);
  });

  it('공백이 낀 빈칸도 한 범위다', () => {
    expect(
      answerCells('되뇌지 않으면 단기 기억은 금방 사라진다.', [{ start: 8, end: 13 }]),
    ).toEqual(['단기 기억']);
  });

  it('치지 않는 글자(한자 괄호, 칸 경계, 겹친 공백)가 앞에 있으면 그만큼 당긴다', () => {
    const text = '엽록체(葉綠體)는  빛을 / 받는다.';
    const start = text.indexOf('빛을');
    expect(answerCells(text, [{ start, end: start + 2 }])).toEqual(['빛을']);
    const after = text.indexOf('받는다');
    expect(answerCells(text, [{ start: after, end: after + 3 }])).toEqual(['받는다']);
  });

  it('칠 글에서 모양이 바뀌는 글자(…)도 바뀐 칸 수만큼 가린다', () => {
    const text = '그리고… 끝';
    expect(answerCells(text, [{ start: 3, end: 4 }])).toEqual(['...']);
  });

  it('빈칸이 없으면 빈 배열이다', () => {
    expect(blankCells('가나다', [])).toEqual([]);
  });
});
