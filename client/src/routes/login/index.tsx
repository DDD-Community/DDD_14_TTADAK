import { createFileRoute } from '@tanstack/react-router';

import { LoginPage } from '@/pages/login/LoginPage';
import { toSafeRedirect } from '@/shared/lib/safe-redirect';

interface LoginSearch {
  /** 로그인한 뒤 돌아갈 앱 안의 주소. 다른 출처를 가리키는 값은 버린다. */
  redirect?: string;
}

export const Route = createFileRoute('/login/')({
  // 라우터는 돌려준 값을 원래 search 위에 덮어쓴다. 키를 빼면 원래 값이 남으므로 undefined로 덮는다.
  validateSearch: (search: Record<string, unknown>): LoginSearch => ({
    redirect: toSafeRedirect(search.redirect),
  }),
  component: LoginPage,
});
