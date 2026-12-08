import { Outlet } from '@tanstack/react-router';
import { TanStackRouterDevtools } from '@tanstack/react-router-devtools';

/** 모든 화면을 감싸는 루트 레이아웃. devtools는 개발 빌드에만 들어간다. */
export const RootLayout = () => (
  <>
    <Outlet />
    <TanStackRouterDevtools position="bottom-right" />
  </>
);
