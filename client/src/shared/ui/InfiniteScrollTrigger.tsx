import { cn } from '@/shared/lib/cn';
import { useIntersection } from '@/shared/lib/use-intersection';
import { Button } from '@/shared/ui/Button';
import { LoadingIndicator } from '@/shared/ui/LoadingIndicator';

export type InfiniteScrollTriggerProps = {
  hasNextPage: boolean;
  isFetchingNextPage: boolean;
  fetchNextPage: () => unknown;
  /** 다음 페이지 받기가 실패했는지. 실패하면 관찰을 멈추고 "다시 시도" 버튼을 보여 준다(같은 요청을 되풀이하지 않게). */
  isFetchNextPageError?: boolean;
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
  isFetchNextPageError = false,
  rootMargin = '200px',
  className,
}: InfiniteScrollTriggerProps) => {
  // 받는 동안 관찰을 멈췄다가 다시 켠다. 다시 켤 때 아직 보이고 있으면(한 페이지가 화면보다 짧을 때) 바로 다음을 받는다.
  const ref = useIntersection<HTMLDivElement>(() => void fetchNextPage(), {
    rootMargin,
    enabled: hasNextPage && !isFetchingNextPage && !isFetchNextPageError,
  });

  if (!hasNextPage) return null;

  return (
    <div ref={ref} className={cn('flex min-h-px justify-center py-6', className)}>
      {isFetchingNextPage && <LoadingIndicator label="더 불러오는 중…" />}
      {!isFetchingNextPage && isFetchNextPageError && (
        <div role="alert" className="flex flex-col items-center gap-3">
          <p className="text-caption-16 font-semibold text-secondary">더 불러오지 못했어요</p>
          <Button variant="secondary" size="sm" onClick={() => void fetchNextPage()}>
            다시 시도
          </Button>
        </div>
      )}
    </div>
  );
};
