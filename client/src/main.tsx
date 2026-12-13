import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';

import { App } from '@/app/App';
import '@/index.css';

// 가짜 서버 모드(`pnpm dev:mock`)에서만 MSW를 켠다. 그 밖의 빌드에서는 이 분기와 mocks 코드가 빠진다.
if (import.meta.env.VITE_API_MOCK === 'true') {
  const { startMockWorker } = await import('@/app/mocks/browser');
  await startMockWorker();
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
