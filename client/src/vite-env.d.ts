/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** 실행 환경. local = 로컬 개발, prod = 프로덕션 */
  readonly VITE_APP_ENV: 'local' | 'prod';
  /** API 서버 base URL */
  readonly VITE_API_BASE_URL: string;
  /** Google OAuth 웹 클라이언트 ID. 서버의 GOOGLE_CLIENT_ID와 같은 값 */
  readonly VITE_GOOGLE_CLIENT_ID: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
