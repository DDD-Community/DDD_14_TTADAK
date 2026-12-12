import { useEffect, useState } from 'react';

import { cn } from '@/shared/lib/cn';

export type LoadingIndicatorProps = {
  /** 스크린리더가 읽을 문구 */
  label?: string;
  className?: string;
};

// 칸 순서는 그리드 순서(TL, TR, BL, BR). 눌림 시작 시각은 Figma 모션의 시계 방향(TL → TR → BR → BL) 차이를 옮겼다.
const DELAYS = [
  '[animation-delay:0ms]',
  '[animation-delay:160ms]',
  '[animation-delay:480ms]',
  '[animation-delay:320ms]',
] as const;

// Figma 변형 "단계=1~4"(731:2744)의 칸 색. 오른쪽 아래 칸은 모든 단계에서 투명도 47%.
const STAGES = [
  ['bg-brand', 'bg-brand-soft', 'bg-brand-pale', 'bg-brand opacity-47'],
  ['bg-brand-pale', 'bg-brand', 'bg-brand', 'bg-brand-soft opacity-47'],
  ['bg-brand', 'bg-brand-pale', 'bg-brand-soft', 'bg-brand opacity-47'],
  ['bg-brand-soft', 'bg-brand', 'bg-brand', 'bg-brand-pale opacity-47'],
] as const;

/** 단계 하나의 길이. 키캡 눌림 한 주기(--animate-keypress 0.667s)와 맞춘다. */
const STAGE_MS = 667;

const prefersReducedMotion = () =>
  typeof window !== 'undefined' &&
  typeof window.matchMedia === 'function' &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches;

/** 로딩 인디케이터. Figma 컴포넌트 "로딩 인디케이터"(731:2744)의 4단계 색 변화와 키캡 눌림 모션. */
export const LoadingIndicator = ({ label = '불러오는 중', className }: LoadingIndicatorProps) => {
  const [stage, setStage] = useState(0);

  useEffect(() => {
    if (prefersReducedMotion()) return undefined;
    const id = window.setInterval(() => setStage((s) => (s + 1) % STAGES.length), STAGE_MS);
    return () => window.clearInterval(id);
  }, []);

  return (
    <span
      role="status"
      className={cn(
        'relative inline-grid size-[45px] shrink-0 grid-cols-2 gap-px rounded-6 p-1 before:absolute before:inset-0 before:rounded-6 before:border-[1.4px] before:border-brand before:opacity-34',
        className,
      )}
    >
      {/* 눌림 애니메이션이 opacity를 바꾸므로, 칸의 색·투명도는 안쪽 span에 따로 둔다. */}
      {DELAYS.map((delay, i) => (
        <span
          key={delay}
          aria-hidden
          className={cn('flex animate-keypress motion-reduce:animate-none', delay)}
        >
          <span className={cn('flex-1 rounded-4', STAGES[stage][i])} />
        </span>
      ))}
      <span className="sr-only">{label}</span>
    </span>
  );
};
