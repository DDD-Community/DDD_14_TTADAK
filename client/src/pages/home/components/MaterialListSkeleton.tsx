import { cn } from '@/shared/lib/cn';

const SKELETON_KEYS = ['a', 'b', 'c', 'd', 'e', 'f'] as const;

const Bar = ({ className }: { className: string }) => (
  <div className={cn('animate-skeleton bg-subtle motion-reduce:animate-none', className)} />
);

/** 처음 불러오는 동안의 자리 카드. MaterialCard와 높이·자리가 같아 결과가 들어와도 화면이 움직이지 않는다. */
export const MaterialListSkeleton = () => (
  <div role="status">
    <span className="sr-only">자료를 불러오는 중…</span>
    <ul aria-hidden className="grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-3">
      {SKELETON_KEYS.map((key) => (
        <li key={key} className="flex flex-col rounded-40 border border-default bg-default p-8">
          <div className="flex h-11 items-center">
            <Bar className="h-6 w-45 rounded-8" />
          </div>
          <div className="mt-2 flex h-6.5 items-center">
            <Bar className="h-3.5 w-30 rounded-6" />
          </div>
          <div className="flex flex-col pt-15">
            <Bar className="h-2 rounded-4" />
            <div className="mt-2.5 flex h-6 items-center">
              <Bar className="h-3.5 w-50 rounded-6" />
            </div>
            <Bar className="mt-4 h-11 rounded-16" />
          </div>
        </li>
      ))}
    </ul>
  </div>
);
