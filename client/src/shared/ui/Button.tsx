import type { ComponentProps, MouseEvent } from 'react';

import { cn } from '@/shared/lib/cn';

export type ButtonVariant = 'primary' | 'secondary' | 'outline' | 'text' | 'destructive';
export type ButtonSize = 'sm' | 'md' | 'lg';

export type ButtonProps = ComponentProps<'button'> & {
  /** 기본 primary. destructive는 지우기·탈퇴처럼 되돌릴 수 없는 동작에 쓴다. */
  variant?: ButtonVariant;
  /** sm 40 · md 44 · lg 50 (docs/specs/client-design-layout.md "버튼 크기") */
  size?: ButtonSize;
  /** 처리 중. 색은 그대로 두고 스피너를 보여 주며 클릭을 막는다. */
  loading?: boolean;
};

const BASE =
  'relative inline-flex shrink-0 cursor-pointer items-center justify-center gap-2 rounded-16 whitespace-nowrap touch-manipulation select-none text-caption-16 font-semibold transition-[background-color,color,border-color,translate] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent disabled:cursor-not-allowed';

// Figma 버튼 설명: pressed는 색이 진해지고 2px 아래로 내려가며, 아래쪽 이너쉐도우가 빠진다.
const PRESSABLE = 'enabled:active:translate-y-0.5 enabled:active:inset-shadow-none';

const SIZE: Record<ButtonSize, string> = {
  sm: 'h-10 px-4.5',
  md: 'h-11 px-6',
  lg: 'h-12.5 px-6',
};

const VARIANT: Record<ButtonVariant, string> = {
  primary: cn(
    PRESSABLE,
    'bg-brand text-white inset-shadow-button enabled:hover:bg-orange-700 enabled:active:bg-brand-dark disabled:bg-gray-250 disabled:inset-shadow-none',
  ),
  destructive: cn(
    PRESSABLE,
    'bg-error text-white inset-shadow-button disabled:bg-gray-250 disabled:inset-shadow-none',
  ),
  secondary: cn(
    PRESSABLE,
    'border-[1.5px] border-strong bg-default text-primary enabled:hover:bg-subtle disabled:border-default disabled:text-disabled',
  ),
  outline: cn(
    PRESSABLE,
    'rounded-full border-[1.5px] border-brand-outline bg-default text-primary enabled:hover:bg-brand-outline-light disabled:border-default disabled:text-disabled',
  ),
  text: 'px-3 text-secondary enabled:hover:text-primary disabled:text-disabled',
};

/** 공통 버튼. 종류·크기·상태는 Figma 컴포넌트 페이지의 "버튼"을 따른다. */
export const Button = ({
  variant = 'primary',
  size = 'md',
  loading = false,
  type = 'button',
  className,
  children,
  onClick,
  ...props
}: ButtonProps) => {
  const handleClick = (event: MouseEvent<HTMLButtonElement>) => {
    if (loading) {
      event.preventDefault();
      return;
    }
    onClick?.(event);
  };

  return (
    <button
      type={type}
      aria-busy={loading || undefined}
      aria-disabled={loading || undefined}
      className={cn(
        BASE,
        SIZE[size],
        VARIANT[variant],
        loading && 'pointer-events-none',
        className,
      )}
      onClick={handleClick}
      {...props}
    >
      {loading && (
        <span
          aria-hidden
          className="size-4 animate-spin rounded-full border-2 border-current border-r-transparent motion-reduce:animate-none"
        />
      )}
      {children}
    </button>
  );
};
