import { useQuery } from '@tanstack/react-query';
import { useCallback, useEffect, useState } from 'react';

import {
  isInProgress,
  type SplitPhase,
  toSplitPhase,
} from '@/features/section-split/lib/splitPhase';
import { getGetMaterialStatusQueryOptions } from '@/shared/api/generated/material/material';

/** 처리 상태를 다시 묻는 간격(openapi `getMaterialStatus`: 2초마다). */
export const POLL_INTERVAL_MS = 2_000;
/** 이만큼 지나면 "보통 1~2분 걸려요"를 보인다(위키 acceptance Q7, 12/10 PM 결정). */
export const SLOW_NOTICE_MS = 10_000;
/** 이만큼 지나도 끝나지 않으면 실패 화면으로 간다(SEC-07, 12/10 PM 결정. 서버와 맞추기는 SEC-27). */
export const SPLIT_TIMEOUT_MS = 120_000;

/**
 * 자료의 처리 상태를 2초마다 물어 보여 줄 화면(SplitPhase)을 정한다.
 * 화면을 떠나면 묻기만 멈추고 서버의 처리는 계속된다. 다시 들어오면 처음부터 다시 묻는다.
 */
export const useSplitProgress = (materialId: number) => {
  const [timedOut, setTimedOut] = useState(false);
  const [slow, setSlow] = useState(false);

  const query = useQuery(
    getGetMaterialStatusQueryOptions(materialId, {
      query: {
        // 들어올 때마다 지금 상태를 다시 묻는다. 캐시된 SPLITTING으로 3.1을 잘못 보여 주지 않게 한다.
        staleTime: 0,
        refetchOnWindowFocus: false,
        // 2분이 지나 3.3을 보여 주는 동안에도 계속 묻는다. 서버가 늦게 끝내면 3.2로 가서,
        // 이미 만든 초안을 [다시 나누기]로 버리지 않게 한다(SEC-27).
        refetchInterval: (q) => (isInProgress(q.state.data?.status) ? POLL_INTERVAL_MS : false),
      },
    }),
  );

  const { refetch } = query;
  const waiting = !timedOut && (query.isPending || isInProgress(query.data?.status));

  useEffect(() => {
    if (!waiting) return undefined;
    const slowId = window.setTimeout(() => setSlow(true), SLOW_NOTICE_MS);
    const timeoutId = window.setTimeout(() => setTimedOut(true), SPLIT_TIMEOUT_MS);
    return () => {
      window.clearTimeout(slowId);
      window.clearTimeout(timeoutId);
    };
  }, [waiting]);

  /** 다시 나누기를 시작한 뒤 부른다. 시간을 처음부터 다시 재고 상태를 바로 묻는다. */
  const restart = useCallback(() => {
    setTimedOut(false);
    setSlow(false);
    void refetch();
  }, [refetch]);

  let phase: SplitPhase | undefined;
  if (query.data) {
    phase = toSplitPhase(query.data);
    if (timedOut && phase === 'in-progress') phase = 'split-failed';
  } else if (timedOut) {
    phase = 'split-failed';
  }

  return {
    phase,
    status: query.data?.status,
    failureReason: query.data?.failureReason ?? null,
    isSplitSucceeded: query.data?.isSplitSucceeded ?? null,
    slow,
    timedOut,
    // 상태를 한 번이라도 받았으면 폴링 중 한 번의 실패는 무시하고 다음 주기에 다시 묻는다.
    error: query.data ? null : query.error,
    restart,
  };
};
