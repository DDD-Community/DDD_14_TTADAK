import type { ReactNode } from 'react';

import { cn } from '@/shared/lib/cn';

export type ChipProps = {
  children: ReactNode;
  className?: string;
};

/**
 * 학습 단계 칩. Figma 컴포넌트 "진행"(241:4527)의 시작 전 상태: 회색 바탕, 회색 글자.
 * 회차 카드에 따라쓰기·빈칸·백지로 놓인다. 누를 수 없다.
 */
export const Chip = ({ children, className }: ChipProps) => (
  <span
    className={cn(
      'inline-flex shrink-0 items-center rounded-full bg-subtle py-1.5 pr-3.5 pl-3 text-caption-14 font-semibold whitespace-nowrap text-tertiary',
      className,
    )}
  >
    {children}
  </span>
);
