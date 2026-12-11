import { cn } from '@/shared/lib/cn';
import { useIntersection } from '@/shared/lib/use-intersection';
import { LoadingIndicator } from '@/shared/ui/LoadingIndicator';

export type InfiniteScrollTriggerProps = {
  hasNextPage: boolean;
  isFetchingNextPage: boolean;
  fetchNextPage: () => unknown;
  /** 끝에 닿기 이만큼 전에 받는다. 기본 '200px' */
  rootMargin?: string;
  className?: string;
};

/**
 * 목록 끝에 두는 무한 스크롤 감지 요소. 보이면 다음 페이지를 부르고, 받는 동안 로딩을 보여 준다.
 * `useInfiniteQuery` 결과를 그대로 넘긴다: `<InfiniteScrollTrigger {...query} />`
 */
export const InfiniteScrollTrigger = ({
  hasNextPage,
  isFetchingNextPage,
  fetchNextPage,
  rootMargin = '200px',
  className,
}: InfiniteScrollTriggerProps) => {
  // 받는 동안 관찰을 멈췄다가 다시 켠다. 다시 켤 때 아직 보이고 있으면(한 페이지가 화면보다 짧을 때) 바로 다음을 받는다.
  const ref = useIntersection<HTMLDivElement>(() => void fetchNextPage(), {
    rootMargin,
    enabled: hasNextPage && !isFetchingNextPage,
  });

  if (!hasNextPage) return null;

  return (
    <div ref={ref} className={cn('flex min-h-px justify-center py-6', className)}>
      {isFetchingNextPage && <LoadingIndicator label="더 불러오는 중" />}
    </div>
  );
};
