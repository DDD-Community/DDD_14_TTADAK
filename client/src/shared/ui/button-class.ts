import { cn } from '@/shared/lib/cn';

export type ButtonVariant = 'primary' | 'secondary' | 'outline' | 'text' | 'destructive';
export type ButtonSize = 'sm' | 'md' | 'lg';

// Figma 컴포넌트 "버튼"(143:678). focus는 Figma 효과 Focus/Purple(보라 3px 바깥 테두리)이다.
export const BASE =
  'relative inline-flex shrink-0 cursor-pointer touch-manipulation items-center justify-center gap-2 rounded-16 whitespace-nowrap select-none text-caption-16 font-semibold transition-[background-color,color,border-color,translate] outline-none focus-visible:ring-3 focus-visible:ring-accent disabled:cursor-not-allowed';

// Figma 버튼 설명: pressed는 색이 진해지고 2px 아래로 내려간다. 이너쉐도우는 12/8 디자인 수정에서 모두 빠졌다.
const PRESSABLE = 'not-disabled:active:translate-y-0.5';

export const SIZE: Record<ButtonSize, string> = {
  sm: 'h-10 px-4.5',
  md: 'h-11 px-6',
  lg: 'h-12.5 px-6',
};

export const VARIANT: Record<ButtonVariant, string> = {
  primary: cn(
    PRESSABLE,
    'bg-brand text-white not-disabled:hover:bg-orange-700 not-disabled:active:bg-brand-dark disabled:bg-gray-250',
  ),
  // Figma "3.2.8 이 회차 빼기" 확인 창의 빨간 버튼. hover·pressed 색은 아직 없어(디자이너 답변 12/9) 눌림 이동만 둔다.
  destructive: cn(PRESSABLE, 'bg-error text-white disabled:bg-gray-250'),
  // pressed 배경은 Figma가 Border/Default 색을 배경으로 쓴다.
  secondary: cn(
    PRESSABLE,
    'border-[1.5px] border-strong bg-default text-primary not-disabled:hover:bg-subtle not-disabled:active:bg-(--border-color-default) disabled:border-default disabled:text-disabled',
  ),
  // pressed 테두리는 Figma 값 #D9690A와 한 단계 차이인 brand-dark(#D9680A) 토큰을 쓴다.
  outline: cn(
    PRESSABLE,
    'rounded-full border border-brand-outline bg-default text-primary not-disabled:hover:bg-brand-outline-light not-disabled:active:border-brand-dark not-disabled:active:bg-brand-outline-light disabled:border-default disabled:text-disabled',
  ),
  text: 'px-3 text-secondary focus-visible:bg-default not-disabled:hover:text-primary not-disabled:active:text-primary disabled:text-disabled',
};

/** 화면을 옮기는 링크를 버튼 모양으로 그릴 때 쓴다. */
export const buttonClassName = ({
  variant = 'primary',
  size = 'md',
}: { variant?: ButtonVariant; size?: ButtonSize } = {}) => cn(BASE, SIZE[size], VARIANT[variant]);
