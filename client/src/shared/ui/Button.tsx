import type { ComponentProps, MouseEvent, ReactNode } from 'react';

import spinnerGray from '@/shared/assets/spinner-gray.svg';
import spinnerWhite from '@/shared/assets/spinner-white.svg';
import { cn } from '@/shared/lib/cn';

export type ButtonVariant = 'primary' | 'secondary' | 'outline' | 'text' | 'destructive';
export type ButtonSize = 'sm' | 'md' | 'lg';

export type ButtonProps = ComponentProps<'button'> & {
  /** 기본 primary. destructive는 지우기·탈퇴처럼 되돌릴 수 없는 동작의 확인 버튼에 쓴다. */
  variant?: ButtonVariant;
  /** sm 40 · md 44 · lg 50 (docs/specs/client-design-layout.md "버튼 크기") */
  size?: ButtonSize;
  /** 처리 중. 색은 그대로 두고 스피너를 보여 주며 클릭을 막는다. */
  loading?: boolean;
  /** 글자 앞 16px 아이콘 */
  icon?: ReactNode;
};

// Figma 컴포넌트 "버튼"(143:678). focus는 Figma 효과 Focus/Purple(보라 3px 바깥 테두리)이다.
const BASE =
  'relative inline-flex shrink-0 cursor-pointer touch-manipulation items-center justify-center gap-2 rounded-16 whitespace-nowrap select-none text-caption-16 font-semibold transition-[background-color,color,border-color,translate] outline-none focus-visible:ring-3 focus-visible:ring-accent disabled:cursor-not-allowed';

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
  // Figma "0.5 설정 · 회원 탈퇴 확인"의 빨간 버튼. hover·pressed 색은 Figma에 없어 눌림 이동만 둔다.
  destructive: cn(
    PRESSABLE,
    'bg-error text-white inset-shadow-button disabled:bg-gray-250 disabled:inset-shadow-none',
  ),
  // pressed 배경은 Figma가 Border/Default 색을 배경으로 쓴다.
  secondary: cn(
    PRESSABLE,
    'border-[1.5px] border-strong bg-default text-primary enabled:hover:bg-subtle enabled:active:bg-(--border-color-default) disabled:border-default disabled:text-disabled',
  ),
  // pressed 테두리는 Figma에 변수 없이 #D9690A로 들어가 있어 가장 가까운 brand-dark(#D9680A)를 쓴다.
  outline: cn(
    PRESSABLE,
    'rounded-full border border-brand-outline bg-default text-primary enabled:hover:bg-brand-outline-light enabled:active:border-brand-dark enabled:active:bg-brand-outline-light disabled:border-default disabled:text-disabled',
  ),
  text: 'px-3 text-secondary focus-visible:bg-default enabled:hover:text-primary enabled:active:text-primary disabled:text-disabled',
};

const SPINNER: Record<ButtonVariant, string> = {
  primary: spinnerWhite,
  destructive: spinnerWhite,
  secondary: spinnerGray,
  outline: spinnerGray,
  text: spinnerGray,
};

/** 공통 버튼. 종류·크기·상태는 Figma 컴포넌트 "버튼"을 따른다. */
export const Button = ({
  variant = 'primary',
  size = 'md',
  loading = false,
  icon,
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
        loading && 'pointer-events-none gap-2.5',
        className,
      )}
      onClick={handleClick}
      {...props}
    >
      {icon && (
        <span aria-hidden className="flex size-4 shrink-0 items-center justify-center">
          {icon}
        </span>
      )}
      {loading && (
        <img
          src={SPINNER[variant]}
          alt=""
          width={18}
          height={18}
          className="size-4.5 shrink-0 animate-spin motion-reduce:animate-none"
        />
      )}
      {children}
    </button>
  );
};
