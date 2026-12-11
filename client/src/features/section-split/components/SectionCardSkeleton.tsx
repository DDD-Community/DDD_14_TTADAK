import { cn } from '@/shared/lib/cn';

export type SectionCardSkeletonProps = {
  /** 첫 카드는 "1회차 · 범위를 찾는 중…"과 주황 테두리로 그린다. */
  first?: boolean;
  /** 카드마다 깜빡임을 조금씩 늦춘다(Figma는 카드마다 0.2초씩 늦다). */
  index: number;
};

const Bar = ({ className, delay }: { className: string; delay: string }) => (
  <div
    aria-hidden
    style={{ animationDelay: delay }}
    className={cn('bg-subtle animate-skeleton motion-reduce:animate-none', className)}
  />
);

/**
 * 나누는 중 회차 카드 자리. Figma 3.1 "회차 목록"(1198:46789): 높이 140, 라운드 20.
 * 3.2 회차 카드와 같은 자리·크기라 결과가 들어와도 화면이 움직이지 않는다(위키 3.1).
 */
export const SectionCardSkeleton = ({ first = false, index }: SectionCardSkeletonProps) => {
  const delay = `${index * 0.2}s`;
  return (
    <li
      className={cn(
        'flex h-35 items-center gap-8 rounded-20 bg-default px-8 py-7',
        first ? 'border-[1.5px] border-orange-150' : 'border border-default',
      )}
    >
      <div className="flex min-w-0 flex-1 flex-col gap-2.5">
        {first ? (
          <div className="flex items-center gap-3">
            <span className="shrink-0 rounded-full bg-brand-light px-2.5 py-1 text-caption-14 font-medium whitespace-nowrap text-brand">
              1회차
            </span>
            <span
              style={{ animationDelay: delay }}
              className="truncate text-caption-14 font-medium text-brand-soft animate-skeleton motion-reduce:animate-none"
            >
              범위를 찾는 중…
            </span>
          </div>
        ) : (
          <Bar className="h-5.5 w-16 rounded-12" delay={delay} />
        )}
        <Bar className={cn('h-6 max-w-full rounded-12', first ? 'w-65' : 'w-55')} delay={delay} />
        <Bar className={cn('h-3.5 max-w-full rounded-8', first ? 'w-50' : 'w-40')} delay={delay} />
      </div>
      <div className="flex items-center gap-1.5">
        <Bar className="h-6.5 w-16 rounded-12" delay={delay} />
        <Bar className="h-6.5 w-10 rounded-12" delay={delay} />
        <Bar className="h-6.5 w-10 rounded-12" delay={delay} />
      </div>
    </li>
  );
};
