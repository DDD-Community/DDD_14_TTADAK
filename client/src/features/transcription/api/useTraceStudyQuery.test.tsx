import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { renderHook, waitFor } from '@testing-library/react';
import { http } from 'msw';
import type { ReactNode } from 'react';
import { describe, expect, it } from 'vitest';

import {
  openStudyRecordHandler,
  recordCellCountsHandler,
  studyResult,
} from '@/features/transcription/api/studyRecord.msw';
import { useTraceStudyQuery } from '@/features/transcription/api/useTraceStudyQuery';
import { server } from '@/test/server';

function wrapper({ children }: { children: ReactNode }) {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
}

describe('useTraceStudyQuery', () => {
  it('판을 열고 그 판에 문장별 칸 수를 남긴다', async () => {
    const requests: { url: string; body: unknown }[] = [];
    server.events.on('request:start', ({ request }) => {
      void request
        .clone()
        .json()
        .then((body: unknown) => requests.push({ url: request.url, body }));
    });
    server.use(
      openStudyRecordHandler({
        studyRecordId: 501,
        activity: 'TYPING',
        sectionOrder: 1,
        sectionTitle: '선사 시대부터 고조선',
        lastOpenedSeq: 2,
        sentences: [
          { sentenceId: 9001, seq: 1, paragraphSeq: 1, text: '光合成', written: false },
          { sentenceId: 9002, seq: 2, paragraphSeq: 2, text: '가나다', written: true },
        ],
      }),
      recordCellCountsHandler(studyResult({ accuracyPercent: 100 })),
    );

    const { result } = renderHook(() => useTraceStudyQuery(7), { wrapper });
    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    server.events.removeAllListeners();

    expect(requests).toEqual([
      { url: expect.stringContaining('/sections/7/study-records'), body: { activity: 'TYPING' } },
      {
        url: expect.stringContaining('/study-records/501/cell-counts'),
        body: {
          cellCounts: [
            { sentenceId: 9001, cellCount: 0 },
            { sentenceId: 9002, cellCount: 3 },
          ],
        },
      },
    ]);
    expect(result.current.data).toMatchObject({
      studyRecordId: 501,
      sectionOrder: 1,
      sectionTitle: '선사 시대부터 고조선',
      lastOpenedSeq: 2,
      completed: false,
    });
    expect(result.current.data?.sentences[1].accuracy).toEqual({ judged: 3, firstCorrect: 3 });
  });

  it('칸 수 남기기가 실패하면 오류로 본다', async () => {
    server.use(
      openStudyRecordHandler({
        studyRecordId: 501,
        activity: 'TYPING',
        sectionOrder: 1,
        sectionTitle: '제목',
        lastOpenedSeq: 0,
        sentences: [],
      }),
      http.put('*/study-records/:studyRecordId/cell-counts', () => Response.error()),
    );
    const { result } = renderHook(() => useTraceStudyQuery(7), { wrapper });
    await waitFor(() => expect(result.current.isError).toBe(true));
  });
});
