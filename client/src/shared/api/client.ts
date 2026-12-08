import axios, { type AxiosRequestConfig } from 'axios';

import {
  type ApiEnvelope,
  type ApiRequestError,
  errorFromEnvelope,
  invalidResponseError,
  isApiEnvelope,
  toApiRequestError,
} from '@/shared/api/error';

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 10_000,
});

/** 생성된 API 함수가 모두 이 함수로 요청한다(orval.config.ts의 mutator). */
export const apiClient = async <T>(
  config: AxiosRequestConfig,
  options?: AxiosRequestConfig,
): Promise<T> => {
  try {
    const response = await api.request<ApiEnvelope<T>>({
      ...config,
      ...options,
      // 얕게 합치면 호출부의 headers가 생성 코드의 headers(Content-Type 등)를 통째로 덮는다.
      headers: Object.assign({}, config.headers, options?.headers),
    });
    const body = response.data;
    // 서버는 성공도 봉투로 응답한다. 봉투가 없으면 계약이 어긋난 것이라 성공으로 넘기지 않는다.
    if (!isApiEnvelope(body)) throw invalidResponseError(response.status);
    if (body.result !== 'SUCCESS') throw errorFromEnvelope(body, response.status);
    return body.data;
  } catch (error) {
    throw toApiRequestError(error);
  }
};

// Orval이 생성 코드의 error·body 타입으로 mutator 파일에서 이 이름들을 찾는다.
export type ErrorType<_Error> = ApiRequestError;
export type BodyType<Body> = Body;
