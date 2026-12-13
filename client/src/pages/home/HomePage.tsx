import { useNavigate } from '@tanstack/react-router';

import { useLogout } from '@/features/auth';

export const HomePage = () => {
  const navigate = useNavigate();
  const { logout, isPending } = useLogout();

  // TODO(#64): 로그인 흐름 확인용 임시 버튼. AppHeader에 로그아웃을 연결하면 옮긴다.
  // 서버 요청이 실패해도 useLogout이 이 기기의 토큰을 지우므로, 결과와 상관없이 로그인 화면으로 간다.
  const handleLogout = () =>
    logout({ onSettled: () => void navigate({ to: '/login', replace: true }) });

  return (
    <main className="flex min-h-svh flex-col items-center justify-center gap-6">
      <h1 className="text-heading-48 font-bold text-brand">타닥</h1>
      <button type="button" onClick={handleLogout} disabled={isPending}>
        로그아웃
      </button>
    </main>
  );
};
