import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { renderHook, waitFor } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import type { ReactNode } from 'react';
import { describe, expect, it } from 'vitest';

import { apiClient } from '@/shared/api/client';
import { API_ERROR_CODE, ApiRequestError } from '@/shared/api/error';
import { useGetMyProfile } from '@/shared/api/generated/member/member';
import { getGetMyProfileMockHandler } from '@/shared/api/generated/member/member.msw';
import { server } from '@/test/server';

const url = (path: string) => `${import.meta.env.VITE_API_BASE_URL}${path}`;

const requestError = async (promise: Promise<unknown>) => {
  try {
    await promise;
  } catch (error) {
    return error;
  }
  throw new Error('요청이 실패하지 않았습니다.');
};

describe('apiClient', () => {
  it('VITE_API_BASE_URL을 기준으로 요청하고 봉투에서 data만 돌려준다', async () => {
    server.use(
      http.get(url('/health'), () =>
        HttpResponse.json({ result: 'SUCCESS', data: { status: 'ok' }, error: null }),
      ),
    );

    await expect(apiClient<{ status: string }>({ url: '/health', method: 'GET' })).resolves.toEqual(
      { status: 'ok' },
    );
  });

  it('호출부가 headers를 넘겨도 요청 설정의 headers가 남는다', async () => {
    let received = new Headers();
    server.use(
      http.post(url('/members'), ({ request }) => {
        received = request.headers;
        return HttpResponse.json({ result: 'SUCCESS', data: null, error: null });
      }),
    );

    await apiClient(
      {
        url: '/members',
        method: 'POST',
        headers: { 'X-From-Config': 'generated' },
        data: {},
      },
      { headers: { 'X-Request-Id': 'abc' } },
    );

    expect(received.get('X-From-Config')).toBe('generated');
    expect(received.get('X-Request-Id')).toBe('abc');
  });

  it('서버 오류 봉투를 status·code·message·fieldErrors가 담긴 ApiRequestError로 던진다', async () => {
    server.use(
      http.post(url('/members'), () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: {
              status: 400,
              code: 'DEFAULT_VALIDATION_FAILED',
              message: '요청 값이 올바르지 않습니다.',
              data: [{ field: 'nickname', reason: '닉네임은 2자 이상이어야 합니다.' }],
            },
          },
          { status: 400 },
        ),
      ),
    );

    const error = await requestError(apiClient({ url: '/members', method: 'POST' }));

    expect(error).toBeInstanceOf(ApiRequestError);
    expect(error).toMatchObject({
      status: 400,
      code: 'DEFAULT_VALIDATION_FAILED',
      message: '요청 값이 올바르지 않습니다.',
      fieldErrors: [{ field: 'nickname', reason: '닉네임은 2자 이상이어야 합니다.' }],
    });
  });

  it('200이어도 result가 ERROR면 ApiRequestError로 던진다', async () => {
    server.use(
      http.get(url('/members/me'), () =>
        HttpResponse.json({
          result: 'ERROR',
          data: null,
          error: { status: 404, code: 'DEFAULT_NOT_FOUND', message: '없습니다.', data: null },
        }),
      ),
    );

    const error = await requestError(apiClient({ url: '/members/me', method: 'GET' }));

    expect(error).toMatchObject({ status: 404, code: 'DEFAULT_NOT_FOUND' });
  });

  it('봉투가 아닌 오류 응답은 HTTP status와 UNKNOWN_ERROR로 던진다', async () => {
    server.use(
      http.get(url('/members/me'), () => new HttpResponse('Bad Gateway', { status: 502 })),
    );

    const error = await requestError(apiClient({ url: '/members/me', method: 'GET' }));

    expect(error).toMatchObject({ status: 502, code: API_ERROR_CODE.UNKNOWN });
  });

  it('봉투가 아닌 성공 응답은 계약 위반으로 보고 UNKNOWN_ERROR로 던진다', async () => {
    server.use(http.get(url('/members/me'), () => HttpResponse.json({ nickname: '홍길동' })));

    const error = await requestError(apiClient({ url: '/members/me', method: 'GET' }));

    expect(error).toMatchObject({ status: 200, code: API_ERROR_CODE.UNKNOWN });
  });

  it('응답을 받지 못하면 status 0과 NETWORK_ERROR로 던진다', async () => {
    server.use(http.get(url('/members/me'), () => HttpResponse.error()));

    const error = await requestError(apiClient({ url: '/members/me', method: 'GET' }));

    expect(error).toMatchObject({ status: 0, code: API_ERROR_CODE.NETWORK });
  });

  it('요청을 취소하면 NETWORK_ERROR가 아닌 CANCELED로 던진다', async () => {
    server.use(http.get(url('/members/me'), () => new Promise(() => {})));
    const controller = new AbortController();

    const pending = requestError(
      apiClient({ url: '/members/me', method: 'GET', signal: controller.signal }),
    );
    controller.abort();

    expect(await pending).toMatchObject({ status: 0, code: API_ERROR_CODE.CANCELED });
  });

  it('result가 SUCCESS·ERROR가 아닌 응답은 봉투로 보지 않는다', async () => {
    server.use(http.get(url('/health'), () => HttpResponse.json({ result: 'ok' })));

    const error = await requestError(apiClient({ url: '/health', method: 'GET' }));

    expect(error).toMatchObject({
      status: 200,
      code: API_ERROR_CODE.UNKNOWN,
      message: '응답 형식이 올바르지 않습니다.',
    });
  });
});

describe('생성된 훅과 MSW 핸들러', () => {
  const wrapper = ({ children }: { children: ReactNode }) => (
    <QueryClientProvider
      client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}
    >
      {children}
    </QueryClientProvider>
  );

  it('생성된 MSW 핸들러는 봉투로 응답하고, 생성된 훅은 봉투를 벗긴 데이터를 준다', async () => {
    server.use(getGetMyProfileMockHandler({ memberId: 1, email: 'user@example.com' }));

    const { result } = renderHook(() => useGetMyProfile(), { wrapper });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(result.current.data).toEqual({ memberId: 1, email: 'user@example.com' });
  });

  it('실패하면 error가 ApiRequestError다', async () => {
    server.use(
      http.get(url('/members/me'), () =>
        HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: {
              status: 401,
              code: 'DEFAULT_UNAUTHENTICATED',
              message: '로그인이 필요합니다.',
              data: null,
            },
          },
          { status: 401 },
        ),
      ),
    );

    const { result } = renderHook(() => useGetMyProfile(), { wrapper });

    await waitFor(() => expect(result.current.isError).toBe(true));
    expect(result.current.error).toBeInstanceOf(ApiRequestError);
    expect(result.current.error?.code).toBe('DEFAULT_UNAUTHENTICATED');
  });
});
