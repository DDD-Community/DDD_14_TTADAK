import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import type { ReactNode } from 'react';
import { describe, expect, it, vi } from 'vitest';

import { GoogleLoginOverlay } from '@/features/auth/components/GoogleLoginOverlay';

// Google 버튼은 실제로는 Google 스크립트가 그리는 iframe이라, 응답만 흉내 내는 버튼으로 바꾼다.
const google = vi.hoisted(() => ({ credential: 'id-token' as string | undefined }));
vi.mock('@react-oauth/google', () => ({
  GoogleOAuthProvider: ({ children }: { children: ReactNode }) => children,
  GoogleLogin: ({ onSuccess }: { onSuccess: (response: { credential?: string }) => void }) => (
    <button onClick={() => onSuccess({ credential: google.credential })}>Google 로그인</button>
  ),
}));

describe('GoogleLoginOverlay', () => {
  it('Google 로그인이 끝나면 ID 토큰을 넘긴다', async () => {
    google.credential = 'id-token';
    const onIdToken = vi.fn();
    render(
      <GoogleLoginOverlay onIdToken={onIdToken}>
        <span>Google로 로그인</span>
      </GoogleLoginOverlay>,
    );

    await userEvent.click(screen.getByRole('button', { name: 'Google 로그인' }));

    expect(onIdToken).toHaveBeenCalledWith('id-token');
  });

  it('ID 토큰이 없으면 onError를 부른다', async () => {
    google.credential = undefined;
    const onIdToken = vi.fn();
    const onError = vi.fn();
    render(
      <GoogleLoginOverlay onIdToken={onIdToken} onError={onError}>
        <span>Google로 로그인</span>
      </GoogleLoginOverlay>,
    );

    await userEvent.click(screen.getByRole('button', { name: 'Google 로그인' }));

    expect(onIdToken).not.toHaveBeenCalled();
    expect(onError).toHaveBeenCalledOnce();
  });

  it('disabled면 Google 버튼을 두지 않는다', () => {
    render(
      <GoogleLoginOverlay onIdToken={vi.fn()} disabled>
        <span>Google로 로그인</span>
      </GoogleLoginOverlay>,
    );

    expect(screen.queryByRole('button', { name: 'Google 로그인' })).not.toBeInTheDocument();
  });
});
