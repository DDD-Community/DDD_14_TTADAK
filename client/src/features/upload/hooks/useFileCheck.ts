import { useCallback, useEffect, useRef, useState } from 'react';

import { checkFiles, type FileCheckResult } from '@/features/upload/lib/checkFiles';

/** 검사 중을 보여 주는 시간. Figma 프로토타입 "검사 중"(1234:21945)이 1.2초 뒤 다음 화면으로 넘어간다. */
export const CHECK_MS = 1200;

const EMPTY: FileCheckResult = { accepted: [], errors: [] };

/**
 * 고른 파일을 검사한다(checkFiles). 검사 중을 1.2초 보여 준 뒤 결과를 낸다.
 * 새 파일을 고르면 이전 오류는 바로 사라진다(위키 2.2.2 "새 파일을 고르면 사라져요").
 * TODO(#102): 통과한 파일(accepted)을 목록으로 쌓고, 쌓인 파일을 checkFiles의 existing으로 넘긴다.
 */
export const useFileCheck = () => {
  const [checking, setChecking] = useState(false);
  const [result, setResult] = useState<FileCheckResult>(EMPTY);
  const timer = useRef<number | undefined>(undefined);

  useEffect(() => () => window.clearTimeout(timer.current), []);

  const check = useCallback((files: File[]) => {
    if (files.length === 0) return;
    const next = checkFiles(files);
    setChecking(true);
    setResult(EMPTY);
    window.clearTimeout(timer.current);
    timer.current = window.setTimeout(() => {
      setChecking(false);
      setResult(next);
    }, CHECK_MS);
  }, []);

  return { checking, errors: result.errors, accepted: result.accepted, check };
};
