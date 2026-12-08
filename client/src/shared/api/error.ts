import axios from 'axios';

export interface FieldError {
  field: string;
  reason: string;
}

// 생성 타입 ApiResponse는 data가 unknown이고 error 필드가 모두 optional이라 직접 정의한다.
export interface ApiEnvelope<T> {
  result: 'SUCCESS' | 'ERROR';
  data: T;
  error: {
    status: number;
    code: string;
    message: string;
    data?: FieldError[] | null;
  } | null;
}

/** 서버 code가 없는 실패(응답 없음, 봉투가 아닌 응답)에 붙이는 code. */
export const API_ERROR_CODE = {
  NETWORK: 'NETWORK_ERROR',
  CANCELED: 'CANCELED',
  TIMEOUT: 'TIMEOUT',
  UNKNOWN: 'UNKNOWN_ERROR',
} as const;

/** 응답을 받지 못한 실패는 `status`가 0이다. */
export class ApiRequestError extends Error {
  readonly status: number;
  readonly code: string;
  readonly fieldErrors: FieldError[];

  constructor(params: {
    status: number;
    code: string;
    message: string;
    fieldErrors?: FieldError[];
  }) {
    super(params.message);
    this.name = 'ApiRequestError';
    this.status = params.status;
    this.code = params.code;
    this.fieldErrors = params.fieldErrors ?? [];
  }
}

export const isApiRequestError = (error: unknown): error is ApiRequestError =>
  error instanceof ApiRequestError;

export const isApiEnvelope = (body: unknown): body is ApiEnvelope<unknown> =>
  typeof body === 'object' &&
  body !== null &&
  'result' in body &&
  (body.result === 'SUCCESS' || body.result === 'ERROR');

export const errorFromEnvelope = (body: ApiEnvelope<unknown>, httpStatus: number) =>
  new ApiRequestError({
    status: body.error?.status ?? httpStatus,
    code: body.error?.code ?? API_ERROR_CODE.UNKNOWN,
    message: body.error?.message ?? '요청을 처리하지 못했습니다.',
    fieldErrors: body.error?.data ?? [],
  });

export const invalidResponseError = (httpStatus: number) =>
  new ApiRequestError({
    status: httpStatus,
    code: API_ERROR_CODE.UNKNOWN,
    message: '응답 형식이 올바르지 않습니다.',
  });

export const toApiRequestError = (error: unknown): ApiRequestError => {
  if (error instanceof ApiRequestError) return error;
  if (axios.isCancel(error)) {
    return new ApiRequestError({
      status: 0,
      code: API_ERROR_CODE.CANCELED,
      message: '요청이 취소되었습니다.',
    });
  }
  if (!axios.isAxiosError(error)) {
    return new ApiRequestError({ status: 0, code: API_ERROR_CODE.UNKNOWN, message: String(error) });
  }

  const { response } = error;
  if (response) {
    return isApiEnvelope(response.data)
      ? errorFromEnvelope(response.data, response.status)
      : invalidResponseError(response.status);
  }
  if (error.code === 'ECONNABORTED' || error.code === 'ETIMEDOUT') {
    return new ApiRequestError({
      status: 0,
      code: API_ERROR_CODE.TIMEOUT,
      message: '응답이 늦어지고 있습니다.',
    });
  }
  return new ApiRequestError({
    status: 0,
    code: API_ERROR_CODE.NETWORK,
    message: '네트워크에 연결할 수 없습니다.',
  });
};
