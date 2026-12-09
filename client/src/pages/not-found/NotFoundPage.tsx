import { Link } from '@tanstack/react-router';

/** 없는 경로에 들어왔을 때 보여 준다. 루트 라우트의 notFoundComponent. */
export const NotFoundPage = () => (
  <main className="flex min-h-svh flex-col items-center justify-center gap-6">
    <h1 className="text-heading-32 font-bold text-primary">페이지를 찾을 수 없어요</h1>
    <p className="text-caption-16 text-secondary">주소가 바뀌었거나 없는 페이지예요.</p>
    <Link
      to="/"
      className="flex h-11 items-center rounded-16 bg-brand px-6 text-caption-16 font-semibold text-white"
    >
      홈으로 가기
    </Link>
  </main>
);
