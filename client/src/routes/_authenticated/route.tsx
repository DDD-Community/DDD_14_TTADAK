import { createFileRoute, redirect } from '@tanstack/react-router';

import { ensureSignedIn } from '@/features/auth';

/**
 * 로그인이 필요한 화면을 감싸는 가드. 이 폴더 아래 라우트는 모두 로그인해야 들어올 수 있다.
 * 로그인하지 않았으면 지금 주소를 `redirect`에 담아 로그인 화면으로 보낸다.
 */
export const Route = createFileRoute('/_authenticated')({
  beforeLoad: async ({ context, location }) => {
    if (await ensureSignedIn(context.queryClient)) return;
    throw redirect({ to: '/login', search: { redirect: location.href }, replace: true });
  },
});
