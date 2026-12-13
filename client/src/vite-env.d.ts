/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** 실행 환경. local = 로컬 개발, prod = 프로덕션 */
  readonly VITE_APP_ENV: 'local' | 'prod';
  /** API 서버 base URL */
  readonly VITE_API_BASE_URL: string;
  /** 'true'면 서버 대신 개발용 가짜 서버(MSW)가 답한다. `pnpm dev:mock`에서만 켠다 */
  readonly VITE_API_MOCK?: 'true';
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
