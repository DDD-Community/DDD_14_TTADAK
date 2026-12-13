import { useCallback, useEffect, useRef, useState } from 'react';

import { SLOW_NOTICE_MS, SPLIT_TIMEOUT_MS } from '@/features/section-split/lib/splitStatus';

/**
 * 나누는 중 기다린 시간. 10초가 지나면 slow, 2분이 지나면 timedOut이 된다.
 * active가 꺼지면(초안·실패가 나오면) 멈추고, 다시 켜지거나 restart를 부르면 처음부터 잰다.
 */
export const useSplitWait = (active: boolean) => {
  const [slow, setSlow] = useState(false);
  const [timedOut, setTimedOut] = useState(false);
  const timers = useRef<ReturnType<typeof setTimeout>[]>([]);

  const stop = useCallback(() => {
    timers.current.forEach(clearTimeout);
    timers.current = [];
  }, []);

  const start = useCallback(() => {
    stop();
    timers.current = [
      setTimeout(() => setSlow(true), SLOW_NOTICE_MS),
      setTimeout(() => setTimedOut(true), SPLIT_TIMEOUT_MS),
    ];
  }, [stop]);

  useEffect(() => {
    if (!active) return undefined;
    start();
    return () => {
      stop();
      // 멈추면 지운다. 다시 켜질 때 앞서 잰 값이 남지 않는다.
      setSlow(false);
      setTimedOut(false);
    };
  }, [active, start, stop]);

  /** 2분을 넘긴 뒤에도 서버가 아직 나누는 중이면, 기다리기를 처음부터 다시 한다. */
  const restart = useCallback(() => {
    setSlow(false);
    setTimedOut(false);
    start();
  }, [start]);

  return { slow: active && slow, timedOut: active && timedOut, restart };
};
