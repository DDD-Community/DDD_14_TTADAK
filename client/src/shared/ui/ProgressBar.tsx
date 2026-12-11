import { cn } from '@/shared/lib/cn';

export type ProgressBarProps = {
  value: number;
  max?: number;
  /** 스크린리더가 읽을 이름. 예: "파일 올리는 중" */
  label: string;
  className?: string;
};

/**
 * 진행 막대. 높이·라운드·채움은 Figma 컴포넌트 "자료 올리기 / 진행 막대 채움"(681:381),
 * 트랙 색은 파운데이션의 진행 막대 예시(#EEEEEE, gray-150)를 따른다.
 */
export const ProgressBar = ({ value, max = 100, label, className }: ProgressBarProps) => {
  const clamped = Math.min(Math.max(value, 0), max);
  const percent = max > 0 ? (clamped / max) * 100 : 0;

  return (
    <div
      role="progressbar"
      aria-label={label}
      aria-valuemin={0}
      aria-valuemax={max}
      aria-valuenow={clamped}
      className={cn('h-1.5 w-full overflow-hidden rounded-3 bg-gray-150', className)}
    >
      <div
        className="h-full rounded-3 bg-brand transition-[width] duration-300 motion-reduce:transition-none"
        style={{ width: `${percent}%` }}
      />
    </div>
  );
};
