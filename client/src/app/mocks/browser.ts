import { setupWorker } from 'msw/browser';

import { handlers } from '@/app/mocks/handlers';

/** 개발용 가짜 서버를 켠다. `pnpm dev:mock`(VITE_API_MOCK=true)에서만 부른다. */
export const startMockWorker = () =>
  setupWorker(...handlers).start({ onUnhandledFrame: 'bypass', quiet: true });
