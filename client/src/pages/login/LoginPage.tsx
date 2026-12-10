import { useNavigate } from '@tanstack/react-router';

import { GoogleLoginOverlay, useLoginWithGoogle } from '@/features/auth';
import { LoginButton } from '@/pages/login/LoginButton';

export const LoginPage = () => {
  const navigate = useNavigate();
  const { loginWithIdToken, isPending } = useLoginWithGoogle();

  const handleIdToken = (idToken: string) =>
    loginWithIdToken(idToken, { onSuccess: () => void navigate({ to: '/' }) });

  return (
    <main>
      <GoogleLoginOverlay onIdToken={handleIdToken} disabled={isPending}>
        <LoginButton icon={null} disabled={isPending}>
          Google로 로그인
        </LoginButton>
      </GoogleLoginOverlay>
    </main>
  );
};
