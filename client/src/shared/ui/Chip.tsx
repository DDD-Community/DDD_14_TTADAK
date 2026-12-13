import type { ReactNode } from 'react';

import iconCheck from '@/shared/assets/icon-check.svg';
import { cn } from '@/shared/lib/cn';
import { Icon } from '@/shared/ui/Icon';

/** idle 시작 전 · current 진행 중(또는 갈 단계) · done 완료 */
export type ChipTone = 'idle' | 'current' | 'done';

export type ChipProps = {
  children: ReactNode;
  /** 기본 idle */
  tone?: ChipTone;
  /** 모양으로만 보이는 상태를 스크린리더에 함께 읽힌다. 예: "완료" */
  statusLabel?: string;
  className?: string;
};

const TONE: Record<ChipTone, string> = {
  idle: 'bg-subtle text-tertiary',
  // Figma 테두리는 안쪽 선이라 칩 크기가 바뀌지 않게 inset ring으로 그린다.
  current: 'bg-default text-brand ring-1 ring-brand ring-inset',
  done: 'bg-brand text-white',
};

/**
 * 학습 단계 칩. Figma 컴포넌트 "진행"(241:4527): 시작 전은 회색 바탕·회색 글자,
 * 진행 중은 주황 테두리·주황 글자, 완료는 주황 바탕·흰 글자와 체크. 누를 수 없다.
 */
export const Chip = ({ children, tone = 'idle', statusLabel, className }: ChipProps) => (
  <span
    className={cn(
      'inline-flex shrink-0 items-center gap-1 rounded-full py-1.5 pr-3.5 pl-3 text-caption-14 font-semibold whitespace-nowrap',
      TONE[tone],
      className,
    )}
  >
    {tone === 'done' && <Icon src={iconCheck} className="size-4" />}
    {children}
    {statusLabel && <span className="sr-only"> {statusLabel}</span>}
  </span>
);
