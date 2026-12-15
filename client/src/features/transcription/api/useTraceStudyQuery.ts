import { useQuery } from '@tanstack/react-query';

import { openStudyRecord, recordCellCounts } from '@/features/transcription/api/studyRecord';
import { cellCountsOf, toTranscriptionSentences } from '@/features/transcription/api/traceStudy';

export const traceStudyQueryKey = (sectionId: number) =>
  ['study-records', 'open', 'TYPING', sectionId] as const;

/** 따라 쓰기 판을 열고 칸 수를 남긴다. 두 요청은 화면을 열 때마다 이 차례로 부른다(계약 초안 #167) */
async function fetchTraceStudy(sectionId: number, signal: AbortSignal) {
  const opened = await openStudyRecord(sectionId, signal);
  const result = await recordCellCounts(
    opened.studyRecordId,
    cellCountsOf(opened.sentences),
    signal,
  );
  return {
    studyRecordId: opened.studyRecordId,
    sectionOrder: opened.sectionOrder,
    sectionTitle: opened.sectionTitle,
    lastOpenedSeq: opened.lastOpenedSeq,
    completed: result.completed,
    /** 열 때 이미 끝난 판이면 서버가 준 쓴 글자 수. 아니면 null */
    writtenCharCount: result.writtenCharCount,
    sentences: toTranscriptionSentences(opened.sentences, result.progress.accuracyPercent),
  };
}

export type TraceStudy = Awaited<ReturnType<typeof fetchTraceStudy>>;

/**
 * 따라 쓰기 화면 데이터. 판은 화면에 들어올 때마다 새로 연다. 치는 동안 다시 물으면 판 상태가 화면과
 * 어긋나므로 창을 다시 보거나 연결이 돌아와도 묻지 않고, 화면을 떠나면 캐시를 버린다.
 */
export const useTraceStudyQuery = (sectionId: number) =>
  useQuery({
    queryKey: traceStudyQueryKey(sectionId),
    queryFn: ({ signal }) => fetchTraceStudy(sectionId, signal),
    staleTime: Infinity,
    gcTime: 0,
    refetchOnWindowFocus: false,
    refetchOnReconnect: false,
  });
