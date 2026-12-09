import { useCallback, useEffect, useRef, useState } from 'react';

/** 검사 중을 보여 주는 시간. Figma 프로토타입 "검사 중"(1234:21945)이 1.2초 뒤 다음 화면으로 넘어간다. */
export const CHECK_MS = 1200;

/**
 * 고른 파일을 검사한다. 지금은 검사 중 상태만 보여 준다.
 * TODO(#101): 형식·용량·개수를 검사하고 오류를 돌려준다.
 * TODO(#102): 통과한 파일을 목록으로 넘긴다.
 */
export const useFileCheck = () => {
  const [checking, setChecking] = useState(false);
  const timer = useRef<number | undefined>(undefined);

  useEffect(() => () => window.clearTimeout(timer.current), []);

  const check = useCallback((files: File[]) => {
    if (files.length === 0) return;
    setChecking(true);
    window.clearTimeout(timer.current);
    timer.current = window.setTimeout(() => setChecking(false), CHECK_MS);
  }, []);

  return { checking, check };
};
