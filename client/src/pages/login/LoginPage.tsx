import { useNavigate, useSearch } from '@tanstack/react-router';

import { GoogleLoginOverlay, useLoginWithGoogle } from '@/features/auth';
import { LoginButton } from '@/pages/login/LoginButton';
import keycapsIllust from '@/shared/assets/illust-login-keycaps.svg';
import googleLogo from '@/shared/assets/logo-google.svg';
import wordmark from '@/shared/assets/logo-wordmark.svg';

export const LoginPage = () => {
  const navigate = useNavigate();
  // 라우트의 validateSearch가 앱 안의 경로만 남긴다.
  const { redirect } = useSearch({ from: '/login/' });
  const { loginWithIdToken, isPending } = useLoginWithGoogle();

  // 가드가 보낸 원래 화면으로 돌아간다. 로그인 화면이 기록에 남지 않게 replace한다.
  const handleIdToken = (idToken: string) =>
    loginWithIdToken(idToken, {
      onSuccess: () => void navigate({ href: redirect ?? '/home', replace: true }),
    });

  return (
    <div className="relative min-h-svh overflow-hidden bg-default">
      {/* 키캡 그림은 화면 가운데를 기준으로 양쪽에 두고, 가운데로 갈수록 흐려진다(Figma 0.3로그인). */}
      <img
        src={keycapsIllust}
        alt=""
        className="pointer-events-none absolute top-[calc(50%-243px)] right-[calc(50%+195px)] max-w-none opacity-30 [mask-image:linear-gradient(to_left,transparent,black_45%)]"
      />
      <img
        src={keycapsIllust}
        alt=""
        className="pointer-events-none absolute top-[calc(50%-243px)] left-[calc(50%+174px)] max-w-none opacity-30 [mask-image:linear-gradient(to_right,transparent,black_45%)]"
      />

      <header className="relative z-10 flex h-20 items-center border-b border-default bg-default pl-55">
        <img src={wordmark} alt="tadak" className="w-22.5" />
      </header>

      {/* 헤더를 포함한 화면 전체의 가운데에 둔다. */}
      <main className="absolute inset-0 flex flex-col items-center justify-center">
        <img src={wordmark} alt="" />
        <h1 className="mt-8.5 text-heading-40 font-bold text-primary">로그인</h1>
        <div className="mt-20">
          <GoogleLoginOverlay onIdToken={handleIdToken} disabled={isPending}>
            <LoginButton icon={<img src={googleLogo} alt="" />} disabled={isPending}>
              Google로 계속하기
            </LoginButton>
          </GoogleLoginOverlay>
        </div>
      </main>
    </div>
  );
};
