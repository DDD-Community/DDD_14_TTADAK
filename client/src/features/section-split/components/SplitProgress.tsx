export type SplitProgressProps = {
  label: string;
};

/**
 * 나누는 중 진행 표시. Figma 3.1 "진행 상황"(1198:46777): 320×8 막대와 주황 문구.
 * 서버가 진행률을 주지 않아(API 계약) 채움은 Figma 모션대로 늘었다 줄기를 되풀이한다.
 */
export const SplitProgress = ({ label }: SplitProgressProps) => (
  <div className="flex flex-wrap items-center gap-4">
    <div
      role="progressbar"
      aria-label={label}
      className="relative h-2 w-80 max-w-full overflow-hidden rounded-4 bg-(--border-color-default)"
    >
      <div className="absolute inset-y-0 left-0 w-1/2 rounded-4 bg-brand animate-split-progress motion-reduce:animate-none" />
    </div>
    <p aria-live="polite" className="text-caption-16 font-semibold text-brand">
      {label}
    </p>
  </div>
);
