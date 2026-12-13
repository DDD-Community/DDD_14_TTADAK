import { cn } from '@/shared/lib/cn';

export type SectionRowSkeletonProps = {
  /** 카드마다 깜빡임을 조금씩 늦춘다. */
  index: number;
};

const Bar = ({ className, delay }: { className: string; delay: string }) => (
  <div
    aria-hidden
    style={{ animationDelay: delay }}
    className={cn('bg-subtle animate-skeleton motion-reduce:animate-none', className)}
  />
);

/** 회차 목록을 불러오는 동안의 카드 자리. `SectionRow`와 같은 높이 170·라운드 28이라 목록이 들어와도 움직이지 않는다. */
export const SectionRowSkeleton = ({ index }: SectionRowSkeletonProps) => {
  const delay = `${index * 0.2}s`;
  return (
    <li className="flex min-h-42.5 items-center gap-8 rounded-28 border border-default bg-default p-8">
      <div className="flex min-w-0 flex-1 flex-col gap-2.5">
        <Bar className="h-5.5 w-16 rounded-12" delay={delay} />
        <Bar className="h-6 w-55 max-w-full rounded-12" delay={delay} />
        <Bar className="h-3.5 w-40 max-w-full rounded-8" delay={delay} />
      </div>
      <div className="flex items-center gap-1.5">
        <Bar className="h-6.5 w-16 rounded-12" delay={delay} />
        <Bar className="h-6.5 w-10 rounded-12" delay={delay} />
        <Bar className="h-6.5 w-10 rounded-12" delay={delay} />
      </div>
    </li>
  );
};
