import { useEffect, useState } from 'react';

import { SLOW_NOTICE_MS, SPLIT_TIMEOUT_MS } from '@/features/section-split/lib/splitStatus';

/**
 * 나누는 중 기다린 시간. 10초가 지나면 slow, 2분이 지나면 timedOut이 된다.
 * active가 꺼지면(초안·실패가 나오면) 멈추고, 다시 켜지면 처음부터 잰다.
 */
export const useSplitWait = (active: boolean) => {
  const [slow, setSlow] = useState(false);
  const [timedOut, setTimedOut] = useState(false);

  useEffect(() => {
    if (!active) return undefined;
    const slowTimer = setTimeout(() => setSlow(true), SLOW_NOTICE_MS);
    const timeoutTimer = setTimeout(() => setTimedOut(true), SPLIT_TIMEOUT_MS);
    return () => {
      clearTimeout(slowTimer);
      clearTimeout(timeoutTimer);
      // 멈추면 지운다. 다시 켜질 때 앞서 잰 값이 남지 않는다.
      setSlow(false);
      setTimedOut(false);
    };
  }, [active]);

  return { slow: active && slow, timedOut: active && timedOut };
};
