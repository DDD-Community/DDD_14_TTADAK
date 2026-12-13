import { GoogleLogin, GoogleOAuthProvider } from '@react-oauth/google';
import { type ReactNode, useLayoutEffect, useRef, useState } from 'react';

// Google 버튼이 허용하는 너비 범위(px).
const MIN_WIDTH = 200;
const MAX_WIDTH = 400;

interface GoogleLoginOverlayProps {
  /** 보여 줄 로그인 버튼(높이 60px 전제). 클릭은 위에 겹친 Google 버튼이 받는다. */
  children: ReactNode;
  onIdToken: (idToken: string) => void;
  onError?: () => void;
  disabled?: boolean;
}

/**
 * 서버는 Google ID 토큰을 받는데, ID 토큰은 Google이 그리는 버튼으로만 안정적으로 받을 수 있다.
 * 그래서 직접 만든 버튼(children) 위에 투명한 Google 버튼을 겹쳐 클릭을 받는다.
 * 키보드·스크린리더도 Google 버튼을 쓰므로 children은 inert로 둔다.
 * Google 스크립트는 이 컴포넌트가 화면에 있을 때만 불러오도록 Provider를 여기에 둔다.
 */
export const GoogleLoginOverlay = ({
  children,
  onIdToken,
  onError,
  disabled = false,
}: GoogleLoginOverlayProps) => {
  const containerRef = useRef<HTMLDivElement>(null);
  const [width, setWidth] = useState(MAX_WIDTH);

  useLayoutEffect(() => {
    // jsdom 등 ResizeObserver가 없는 환경에서는 최대 너비를 그대로 쓴다.
    const observer =
      typeof ResizeObserver === 'undefined'
        ? null
        : new ResizeObserver(([entry]) => {
            setWidth(Math.min(MAX_WIDTH, Math.max(MIN_WIDTH, Math.round(entry.contentRect.width))));
          });
    if (containerRef.current) observer?.observe(containerRef.current);
    return () => observer?.disconnect();
  }, []);

  return (
    <GoogleOAuthProvider clientId={import.meta.env.VITE_GOOGLE_CLIENT_ID}>
      <div ref={containerRef} className="relative w-fit">
        <div inert={!disabled}>{children}</div>
        {!disabled && (
          /* opacity-0이면 Google iframe에 클릭이 제대로 전달되지 않아, 눈에 안 띌 만큼만 남긴다. */
          <div className="absolute inset-0 flex items-center justify-center overflow-hidden opacity-[0.01]">
            {/* Google 버튼은 높이가 40px까지라, 세로만 늘려 60px 버튼 전체가 눌리게 한다. */}
            <div className="scale-y-150">
              <GoogleLogin
                width={width}
                onSuccess={({ credential }) => (credential ? onIdToken(credential) : onError?.())}
                onError={onError}
              />
            </div>
          </div>
        )}
      </div>
    </GoogleOAuthProvider>
  );
};
