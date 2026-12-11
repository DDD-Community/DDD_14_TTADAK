import { fileURLToPath, URL } from 'node:url';

import tailwindcss from '@tailwindcss/vite';
import { tanstackRouter } from '@tanstack/router-plugin/vite';
import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

// https://vite.dev/config/
export default defineConfig({
  // tanstackRouter는 react()보다 앞에 둔다. src/routes/를 읽어 src/routeTree.gen.ts를 만든다.
  plugins: [tanstackRouter({ target: 'react', autoCodeSplitting: true }), react(), tailwindcss()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    // 로컬 서버(8080)는 CORS를 열지 않는다. 개발 서버가 `/api` 요청을 서버로 넘겨 브라우저에는 같은 출처로 보이게 한다.
    // 서버 경로에는 `/api`가 없으므로 떼고 넘긴다. local의 VITE_API_BASE_URL이 `/api`다.
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
    restoreMocks: true,
  },
});
