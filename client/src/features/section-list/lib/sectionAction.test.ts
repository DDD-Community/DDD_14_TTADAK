import { describe, expect, it } from 'vitest';

import { getSectionAction, toSectionRows } from '@/features/section-list/lib/sectionAction';
import type { SectionStep } from '@/shared/api/generated/model/sectionStep';
import type { StepStatus } from '@/shared/api/generated/model/stepStatus';

const steps = (typing: StepStatus, blanks: StepStatus, recall: StepStatus): SectionStep[] => [
  { activity: 'TYPING', status: typing },
  { activity: 'BLANKS', status: blanks },
  { activity: 'RECALL', status: recall },
];

const NONE = steps('NOT_STARTED', 'NOT_STARTED', 'NOT_STARTED');

describe('getSectionAction', () => {
  it('세 단계가 모두 시작 전이면 시작하기, 따라쓰기로 간다', () => {
    expect(getSectionAction(NONE)).toEqual({ label: '시작하기', activity: 'TYPING' });
  });

  it('진행 중인 단계가 있으면 이어서 하기, 그 단계로 간다', () => {
    expect(getSectionAction(steps('COMPLETED', 'IN_PROGRESS', 'NOT_STARTED'))).toEqual({
      label: '이어서 하기',
      activity: 'BLANKS',
    });
  });

  it('진행 중인 단계가 있으면 백지를 마쳤어도 이어서 하기다', () => {
    expect(getSectionAction(steps('IN_PROGRESS', 'COMPLETED', 'COMPLETED'))).toEqual({
      label: '이어서 하기',
      activity: 'TYPING',
    });
  });

  it('백지를 마친 회차는 다시하기, 따라쓰기로 간다(LOG-905)', () => {
    expect(getSectionAction(steps('NOT_STARTED', 'NOT_STARTED', 'COMPLETED'))).toEqual({
      label: '다시하기',
      activity: 'TYPING',
    });
  });

  it('그 밖에는 이어서 하기, 마치지 않은 첫 단계로 간다', () => {
    expect(getSectionAction(steps('COMPLETED', 'NOT_STARTED', 'NOT_STARTED'))).toEqual({
      label: '이어서 하기',
      activity: 'BLANKS',
    });
  });

  it('빠진 단계는 시작 전으로 본다', () => {
    expect(getSectionAction([])).toEqual({ label: '시작하기', activity: 'TYPING' });
  });
});

describe('toSectionRows', () => {
  it('모든 회차가 시작 전이면 첫 회차만 강조하고 그 따라쓰기 칩을 갈 단계로 보인다', () => {
    const { rows, firstStart } = toSectionRows([{ steps: NONE }, { steps: NONE }]);

    expect(firstStart).toBe(true);

    expect(rows.map((row) => row.active)).toEqual([true, false]);
    expect(rows[0]?.tones).toEqual({ TYPING: 'current', BLANKS: 'idle', RECALL: 'idle' });
    expect(rows[1]?.tones).toEqual({ TYPING: 'idle', BLANKS: 'idle', RECALL: 'idle' });
  });

  it('하던 회차가 있으면 이어서 하기 회차를 모두 강조한다', () => {
    const { rows, firstStart } = toSectionRows([
      { steps: steps('COMPLETED', 'COMPLETED', 'COMPLETED') },
      { steps: steps('COMPLETED', 'IN_PROGRESS', 'NOT_STARTED') },
      { steps: steps('COMPLETED', 'NOT_STARTED', 'NOT_STARTED') },
      { steps: NONE },
    ]);

    expect(firstStart).toBe(false);
    expect(rows.map((row) => row.active)).toEqual([false, true, true, false]);
    expect(rows[1]?.tones).toEqual({ TYPING: 'done', BLANKS: 'current', RECALL: 'idle' });
  });

  it('이어서 하기 회차가 없으면 강조하는 회차가 없다', () => {
    const { rows } = toSectionRows([
      { steps: steps('COMPLETED', 'COMPLETED', 'COMPLETED') },
      { steps: NONE },
    ]);

    expect(rows.map((row) => row.active)).toEqual([false, false]);
  });

  it('회차가 없으면 처음 시작으로 보지 않는다', () => {
    expect(toSectionRows([])).toEqual({ rows: [], firstStart: false });
  });
});
