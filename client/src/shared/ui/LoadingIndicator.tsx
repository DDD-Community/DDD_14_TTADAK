import { cn } from '@/shared/lib/cn';

export type LoadingIndicatorProps = {
  /** 스크린리더가 읽을 문구 */
  label?: string;
  className?: string;
};

// 키캡 네 칸이 시계 방향(TL → TR → BR → BL)으로 차례로 눌린다. Figma 모션의 시작 시각 차이를 그대로 옮겼다.
const KEYS = [
  { color: 'bg-brand', delay: '[animation-delay:0ms]' },
  { color: 'bg-brand-soft', delay: '[animation-delay:160ms]' },
  { color: 'bg-brand-pale', delay: '[animation-delay:480ms]' },
  { color: 'bg-brand opacity-47', delay: '[animation-delay:320ms]' },
] as const;

/** 로딩 인디케이터. Figma 컴포넌트 "로딩 인디케이터"(731:2744)의 1단계 색과 키캡 눌림 모션. */
export const LoadingIndicator = ({ label = '불러오는 중', className }: LoadingIndicatorProps) => (
  <span
    role="status"
    className={cn(
      'relative inline-grid size-[45px] shrink-0 grid-cols-2 gap-px rounded-6 p-1 before:absolute before:inset-0 before:rounded-6 before:border-[1.4px] before:border-brand before:opacity-34',
      className,
    )}
  >
    {/* 눌림 애니메이션이 opacity를 바꾸므로, 칸의 색·투명도는 안쪽 span에 따로 둔다. */}
    {KEYS.map(({ color, delay }) => (
      <span
        key={delay}
        aria-hidden
        className={cn('flex animate-keypress motion-reduce:animate-none', delay)}
      >
        <span className={cn('flex-1 rounded-4', color)} />
      </span>
    ))}
    <span className="sr-only">{label}</span>
  </span>
);
