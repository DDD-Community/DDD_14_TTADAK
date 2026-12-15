import { Fragment } from 'react';

import iconCheck from '@/shared/assets/icon-check.svg';
import { cn } from '@/shared/lib/cn';
import { Icon } from '@/shared/ui';

export type StepState = 'done' | 'current' | 'todo';

const STEPS = ['따라쓰기', '빈칸', '백지'] as const;

const STATE_LABEL: Record<StepState, string> = {
  done: '마침',
  current: '지금 단계',
  todo: '시작 전',
};

const CHIP_CLASS: Record<StepState, string> = {
  done: 'bg-brand text-white',
  current: 'border border-brand bg-default text-brand',
  todo: 'bg-subtle text-tertiary',
};

/**
 * 단계 표시(Figma 4.1.11·4.1.12 "단계 표시", 컴포넌트 "진행"). 따라쓰기·빈칸·백지 칩을 선으로 잇는다.
 * 마친 단계는 주황 바탕에 체크, 지금 단계는 주황 테두리, 시작 전은 회색. 칩 사이 10, 칩 높이 34.
 * 앞 칩이 시작 전이 아니면 잇는 선을 주황으로 그린다.
 */
export const StepIndicator = ({
  states,
}: {
  states: readonly [StepState, StepState, StepState];
}) => (
  <ol aria-label="학습 단계" className="flex items-center gap-2.5">
    {STEPS.map((step, index) => (
      <Fragment key={step}>
        {index > 0 && (
          <li
            aria-hidden
            className={cn(
              'h-px w-6.5',
              states[index - 1] === 'todo' ? 'bg-(--border-color-default)' : 'bg-brand',
            )}
          />
        )}
        <li
          aria-current={states[index] === 'current' ? 'step' : undefined}
          className={cn(
            'flex h-8.5 items-center gap-1.5 rounded-full py-1.5 pr-3.5 pl-3 text-caption-14 font-semibold whitespace-nowrap',
            CHIP_CLASS[states[index]],
          )}
        >
          {states[index] === 'done' && <Icon src={iconCheck} className="size-4" />}
          {step}
          <span className="sr-only">({STATE_LABEL[states[index]]})</span>
        </li>
      </Fragment>
    ))}
  </ol>
);
