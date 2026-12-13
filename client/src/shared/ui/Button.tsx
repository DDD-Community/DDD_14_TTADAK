import type { ComponentProps, MouseEvent, ReactNode } from 'react';

import spinnerGray from '@/shared/assets/spinner-gray.svg';
import spinnerWhite from '@/shared/assets/spinner-white.svg';
import { cn } from '@/shared/lib/cn';
import { BASE, type ButtonSize, type ButtonVariant, SIZE, VARIANT } from '@/shared/ui/button-class';

export type ButtonProps = ComponentProps<'button'> & {
  /** 기본 primary. destructive는 "이 회차 빼기"처럼 되돌리기 어려운 동작의 확인 버튼에 쓴다. */
  variant?: ButtonVariant;
  /** sm 40 · md 44 · lg 50 (docs/specs/client-design-layout.md "버튼 크기") */
  size?: ButtonSize;
  /** 처리 중. 색은 그대로 두고 스피너를 보여 주며 클릭을 막는다. */
  loading?: boolean;
  /** 글자 앞 16px 아이콘 */
  icon?: ReactNode;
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
