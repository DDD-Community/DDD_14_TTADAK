import type { ComponentProps } from 'react';

import { cn } from '@/shared/lib/cn';

export type MoreButtonProps = Omit<ComponentProps<'button'>, 'children'> & {
  /** 스크린리더가 읽을 이름. 예: "자료 더보기" */
  'aria-label': string;
};

/**
 * ⋯ 버튼. Figma 컴포넌트 "더보기 버튼"(143:717).
 * 열린 상태(aria-expanded)는 Figma의 selected 상태로 그린다.
 */
export const MoreButton = ({ className, type = 'button', ...props }: MoreButtonProps) => (
  <button
    type={type}
    className={cn(
      'inline-flex size-11 shrink-0 cursor-pointer touch-manipulation items-center justify-center rounded-12 border-[1.5px] border-strong bg-default text-title-20 font-medium text-secondary outline-none transition-colors hover:bg-subtle focus-visible:border focus-visible:border-default focus-visible:bg-default focus-visible:ring-3 focus-visible:ring-accent aria-expanded:bg-(--border-color-default) aria-expanded:text-primary',
      className,
    )}
    {...props}
  >
    <span aria-hidden>⋯</span>
  </button>
);
