interface ErrorPageProps {
  error: unknown;
  onRetry: () => void;
}

/** 라우트 렌더링·loader에서 처리하지 못한 에러를 보여 준다. 루트 라우트의 errorComponent가 쓴다. */
export const ErrorPage = ({ error, onRetry }: ErrorPageProps) => (
  <main className="flex min-h-svh flex-col items-center justify-center gap-6">
    <h1 className="text-heading-32 font-bold text-primary">문제가 생겼어요</h1>
    <p className="text-caption-16 text-secondary">잠시 후 다시 시도해 주세요.</p>
    {import.meta.env.VITE_APP_ENV === 'local' && error instanceof Error && (
      <pre className="max-w-full overflow-auto text-caption-14 text-error">{error.message}</pre>
    )}
    <button
      type="button"
      onClick={onRetry}
      className="h-11 rounded-16 bg-brand px-6 text-caption-16 font-semibold text-white"
    >
      다시 시도
    </button>
  </main>
);
