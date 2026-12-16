import { createFileRoute, redirect } from '@tanstack/react-router';

import { ensureSignedIn } from '@/features/auth';
import { OnboardingPage } from '@/pages/onboarding/OnboardingPage';

/** 시작 화면(Figma 0.1, 위키 SCR-ENT-01). 로그인하지 않은 사람이 보는 화면이라 로그인했으면 내 자료로 보낸다. */
export const Route = createFileRoute('/')({
  beforeLoad: async ({ context }) => {
    // 확인에 실패하면 시작 화면을 보여 준다. 공개 화면이라 에러 화면으로 막지 않는다.
    const signedIn = await ensureSignedIn(context.queryClient).catch(() => false);
    if (signedIn) throw redirect({ to: '/home', replace: true });
  },
  component: OnboardingPage,
});
