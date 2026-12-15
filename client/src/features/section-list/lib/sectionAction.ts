import type { ActivityType } from '@/shared/api/generated/model/activityType';
import type { SectionStep } from '@/shared/api/generated/model/sectionStep';
import type { StepStatus } from '@/shared/api/generated/model/stepStatus';
import type { ChipTone } from '@/shared/ui';

/** 단계 칩과 버튼이 쓰는 순서. 서버도 회차마다 이 순서로 준다. */
export const ACTIVITIES = ['TYPING', 'BLANKS', 'RECALL'] as const satisfies ActivityType[];

/** 버튼 글자는 Figma 4.0 카드 변형을 따른다(위키의 "다시 하기"보다 Figma 우선). */
export type SectionActionLabel = '시작하기' | '이어서 하기' | '다시하기';

export type SectionAction = {
  label: SectionActionLabel;
  /** 버튼을 누르면 갈 단계. 따라 쓰기 화면과 이으면 쓴다. */
  activity: ActivityType;
};

export type SectionRow = {
  action: SectionAction;
  /** 주황 테두리와 주 버튼으로 강조한다. */
  active: boolean;
  tones: Record<ActivityType, ChipTone>;
};

const statusOf = (steps: SectionStep[], activity: ActivityType): StepStatus =>
  steps.find((step) => step.activity === activity)?.status ?? 'NOT_STARTED';

/**
 * 회차 버튼(LOG-907). 위에서부터 처음 맞는 줄을 쓴다.
 * API에 "가장 최근에 연 단계"와 "완료한 적 있음"이 없어 단계 상태만으로 정한다.
 */
export const getSectionAction = (steps: SectionStep[]): SectionAction => {
  const statuses = ACTIVITIES.map((activity) => ({ activity, status: statusOf(steps, activity) }));
  if (statuses.every(({ status }) => status === 'NOT_STARTED'))
    return { label: '시작하기', activity: 'TYPING' };
  const inProgress = statuses.find(({ status }) => status === 'IN_PROGRESS');
  if (inProgress) return { label: '이어서 하기', activity: inProgress.activity };
  // 회차 완료는 백지를 한 번이라도 마친 것이다(LOG-905).
  if (statusOf(steps, 'RECALL') === 'COMPLETED') return { label: '다시하기', activity: 'TYPING' };
  const next = statuses.find(({ status }) => status !== 'COMPLETED');
  return { label: '이어서 하기', activity: next?.activity ?? 'TYPING' };
};

const TONE: Record<StepStatus, ChipTone> = {
  NOT_STARTED: 'idle',
  IN_PROGRESS: 'current',
  COMPLETED: 'done',
};

/**
 * 회차 카드의 버튼·강조·칩 모양(Figma 4.0). 모든 회차가 시작 전이면 "처음 시작" 화면이라
 * 첫 회차만 강조하고 그 따라쓰기 칩을 갈 단계로 보인다. 그 밖에는 이어서 하기 회차를 모두 강조한다.
 */
export const toSectionRows = (
  sections: { steps?: SectionStep[] }[],
): { rows: SectionRow[]; firstStart: boolean } => {
  const actions = sections.map(({ steps = [] }) => getSectionAction(steps));
  // 회차가 없으면 처음 시작 안내("1회차부터")를 보이지 않는다.
  const firstStart = actions.length > 0 && actions.every((action) => action.label === '시작하기');

  const rows = sections.map(({ steps = [] }, index) => {
    const action = actions[index] ?? getSectionAction(steps);
    const tones: Record<ActivityType, ChipTone> = {
      TYPING: firstStart && index === 0 ? 'current' : TONE[statusOf(steps, 'TYPING')],
      BLANKS: TONE[statusOf(steps, 'BLANKS')],
      RECALL: TONE[statusOf(steps, 'RECALL')],
    };
    return {
      action,
      active: firstStart ? index === 0 : action.label === '이어서 하기',
      tones,
    };
  });
  return { rows, firstStart };
};
