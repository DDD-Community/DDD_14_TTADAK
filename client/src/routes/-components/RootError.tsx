import { useQueryErrorResetBoundary } from '@tanstack/react-query';
import { useRouter } from '@tanstack/react-router';
import type { ErrorComponentProps } from '@tanstack/react-router';

import { ErrorPage } from '@/pages/error/ErrorPage';

/**
 * 루트 에러 경계. 다시 시도하면 Query 에러 상태와 경계를 풀고 현재 라우트의 loader를 다시 실행한다.
 * `useSuspenseQuery` 에러도 여기서 잡히므로 Query 쪽 reset을 함께 부른다.
 */
export const RootError = ({ error, reset }: ErrorComponentProps) => {
  const router = useRouter();
  const queryErrorResetBoundary = useQueryErrorResetBoundary();

  const handleRetry = () => {
    queryErrorResetBoundary.reset();
    reset();
    void router.invalidate();
  };

  return <ErrorPage error={error} onRetry={handleRetry} />;
};
