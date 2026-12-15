import { useCallback, useRef } from 'react';

import { updateLastOpenedSeq } from '@/features/transcription/api/studyRecord';
import { isApiRequestError } from '@/shared/api/error';

/** 판이 이미 끝나 위치를 더 받지 않는다(계약 초안 #167). 이 뒤로는 보내지 않는다 */
const NOT_IN_PROGRESS = 'STUDY_RECORD_NOT_IN_PROGRESS';

/**
 * 이어 하기 위치(`lastOpenedSeq`, LOG-906)를 남기는 함수. 문장을 열 때와 ✕를 누를 때 부른다.
 * 저장은 치기를 막지 않도록 기다리지 않고, 실패해도 알리지 않는다(다음에 열 때 다시 보낸다).
 * 서버에 있는 값과 같으면 보내지 않고, 0(연 문장 없음)도 보내지 않는다.
 */
export function useLastOpenedSeqSaver(studyRecordId: number, savedSeq: number) {
  const saved = useRef(savedSeq);
  const stopped = useRef(false);

  return useCallback(
    (seq: number) => {
      if (stopped.current || seq < 1 || seq === saved.current) return;
      const previous = saved.current;
      saved.current = seq;
      updateLastOpenedSeq(studyRecordId, seq).catch((error: unknown) => {
        if (isApiRequestError(error) && error.code === NOT_IN_PROGRESS) {
          stopped.current = true;
          return;
        }
        // 실패한 값은 남지 않았으니, 같은 문장을 다시 열거나 ✕를 누르면 다시 보낸다
        if (saved.current === seq) saved.current = previous;
      });
    },
    [studyRecordId],
  );
}
