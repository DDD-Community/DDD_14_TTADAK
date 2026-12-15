import { useQuery } from '@tanstack/react-query';

import { recordCellCounts } from '@/features/transcription/api/studyRecord';
import { cellCountsOf } from '@/features/transcription/api/traceStudy';
import type { TranscriptionSentence } from '@/features/transcription/model/trace/transcription';

/**
 * 단계 완료 화면의 쓴 글자 수(TRN-15). 칸 수 남기기를 다시 불러 응답의 `writtenCharCount`를 쓴다.
 * 이미 칸 수를 남긴 판이면 서버는 보낸 값을 버리고 지금 값을 돌려준다(AC-8).
 *
 * 서버가 끝나지 않은 판(건너뛴 문장이 남음)에도 쓴 문장의 칸 수 합을 준다고 가정한다(12/14 결정, BE 작업 전).
 * 그 전까지 끝나지 않은 판은 null이 와서 글자 수를 숨긴다.
 * 끝난 판에 다시 부르면 409라(AC-11) 문장 기록(#222)을 보내게 되면 그 응답의 `writtenCharCount`로 바꾼다.
 */
export const useWrittenCharCount = (
  studyRecordId: number,
  sentences: TranscriptionSentence[],
  enabled: boolean,
) =>
  useQuery({
    queryKey: ['study-records', studyRecordId, 'written-char-count'] as const,
    queryFn: async ({ signal }) =>
      (await recordCellCounts(studyRecordId, cellCountsOf(sentences), signal)).writtenCharCount,
    enabled,
    staleTime: 0,
    // 4xx도 다시 보내지 않는다. 같은 요청을 다시 보내도 서버 값은 그대로다(AC-8)
    retry: false,
    gcTime: 0,
    refetchOnWindowFocus: false,
    refetchOnReconnect: false,
  });
