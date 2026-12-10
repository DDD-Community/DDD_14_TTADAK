import axios, { type InternalAxiosRequestConfig } from 'axios';

import { api } from '@/shared/api/client';
import { isApiEnvelope } from '@/shared/api/error';

declare module 'axios' {
  interface AxiosRequestConfig {
    /** 401이어도 재발급하지 않는다. 이미 새 토큰으로 다시 보낸 요청이거나 재발급 요청 자체다. */
    authRetried?: boolean;
  }
}

/** 서버가 액세스 토큰이 없거나 무효할 때 주는 code. 이 401만 재발급 대상이다. */
const ACCESS_TOKEN_REJECTED = 'DEFAULT_UNAUTHENTICATED';

/**
 * 절대 URL은 `VITE_API_BASE_URL`이 아닌 다른 호스트일 수 있어 토큰을 보내지 않는다.
 * 상대 경로는 같은 서버로 간다고 보므로, `api`의 baseURL을 요청마다 바꾸지 않는다.
 */
const isOwnServer = ({ url = '' }: InternalAxiosRequestConfig) =>
  !/^([a-z][a-z\d+\-.]*:)?\/\//i.test(url);

const isAccessTokenRejected = (error: unknown) => {
  if (!axios.isAxiosError(error) || error.response?.status !== 401) return false;
  const body: unknown = error.response.data;
  return isApiEnvelope(body) && body.error?.code === ACCESS_TOKEN_REJECTED;
};

export interface AuthHandlers {
  getAccessToken: () => string | null;
  /**
   * 401을 받으면 그 요청에 실어 보낸 액세스 토큰으로 부른다.
   * 새 액세스 토큰을 돌려주면 원래 요청을 한 번 다시 보내고, null이면 그대로 실패한다.
   */
  refreshAccessToken: (failedToken: string | null) => Promise<string | null>;
}

/**
 * `api`에 인증 헤더와 401 재발급을 붙인다. 토큰을 가진 auth feature가 앱 시작 때 부른다.
 * 헤더는 인증이 필요 없는 요청에도 붙인다. 서버가 공개 경로의 토큰은 읽지 않기 때문이다.
 * 재발급은 경로가 아니라 서버 code로 판단하므로, 공개 API 목록을 따로 관리하지 않는다.
 * shared는 feature를 import할 수 없어서, 토큰을 다루는 방법을 밖에서 받는다. 돌려준 함수로 해제한다.
 */
export const registerAuthHandlers = (handlers: AuthHandlers) => {
  const withToken = (config: InternalAxiosRequestConfig, token: string | null) => {
    if (token) config.headers.set('Authorization', `Bearer ${token}`);
    return config;
  };

  const request = api.interceptors.request.use((config) =>
    isOwnServer(config) ? withToken(config, handlers.getAccessToken()) : config,
  );
  const response = api.interceptors.response.use(undefined, async (error: unknown) => {
    const config = axios.isAxiosError(error) ? error.config : undefined;
    if (!isAccessTokenRejected(error) || !config || config.authRetried || !isOwnServer(config))
      throw error;

    const sent = config.headers.get('Authorization');
    const failedToken = typeof sent === 'string' ? sent.replace(/^Bearer /, '') : null;
    const token = await handlers.refreshAccessToken(failedToken);
    if (!token) throw error;
    config.authRetried = true;
    return api.request(withToken(config, token));
  });

  return () => {
    api.interceptors.request.eject(request);
    api.interceptors.response.eject(response);
  };
};
