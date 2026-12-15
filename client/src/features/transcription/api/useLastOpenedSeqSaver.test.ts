import { renderHook, waitFor } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { describe, expect, it } from 'vitest';

import { useLastOpenedSeqSaver } from '@/features/transcription/api/useLastOpenedSeqSaver';
import { server } from '@/test/server';

/** PATCH 요청 본문을 모은다. status를 주면 그 상태로 실패한다 */
const recordPatches = (fail?: { status: number; code: string }) => {
  const bodies: unknown[] = [];
  server.use(
    http.patch('*/study-records/:studyRecordId', async ({ request, params }) => {
      bodies.push([params.studyRecordId, await request.json()]);
      if (fail) {
        return HttpResponse.json(
          {
            result: 'ERROR',
            data: null,
            error: { status: fail.status, code: fail.code, message: '' },
          },
          { status: fail.status },
        );
      }
      return HttpResponse.json({ result: 'SUCCESS', data: null, error: null });
    }),
  );
  return bodies;
};

describe('useLastOpenedSeqSaver', () => {
  it('연 문장을 보내고, 서버에 있는 값과 같거나 0이면 보내지 않는다', async () => {
    const bodies = recordPatches();
    const { result } = renderHook(() => useLastOpenedSeqSaver(7, 2));

    result.current(2);
    result.current(0);
    result.current(3);
    result.current(3);

    await waitFor(() => expect(bodies).toEqual([['7', { lastOpenedSeq: 3 }]]));
  });

  it('판이 끝났다는 409를 받으면 더 보내지 않는다', async () => {
    const bodies = recordPatches({ status: 409, code: 'STUDY_RECORD_NOT_IN_PROGRESS' });
    const { result } = renderHook(() => useLastOpenedSeqSaver(7, 0));

    result.current(1);
    await waitFor(() => expect(bodies).toHaveLength(1));
    await new Promise((resolve) => setTimeout(resolve, 0));
    result.current(2);
    await new Promise((resolve) => setTimeout(resolve, 20));

    expect(bodies).toHaveLength(1);
  });

  it('다른 실패면 같은 문장을 다시 열 때 다시 보낸다', async () => {
    const bodies = recordPatches({ status: 500, code: 'INTERNAL_SERVER_ERROR' });
    const { result } = renderHook(() => useLastOpenedSeqSaver(7, 0));

    result.current(1);
    await waitFor(() => expect(bodies).toHaveLength(1));
    await new Promise((resolve) => setTimeout(resolve, 0));
    result.current(1);

    await waitFor(() => expect(bodies).toHaveLength(2));
  });
});
